package com.zqgym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqgym.common.exception.BusinessException;
import com.zqgym.dao.mapper.ClassBookingMapper;
import com.zqgym.entity.ClassBooking;
import com.zqgym.entity.FitnessClass;
import com.zqgym.entity.enums.BookingStatus;
import com.zqgym.entity.enums.ClassStatus;
import com.zqgym.service.ClassBookingService;
import com.zqgym.service.FitnessClassService;
import com.zqgym.service.MemberService;
import com.zqgym.service.MembershipCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassBookingServiceImpl extends ServiceImpl<ClassBookingMapper, ClassBooking> 
        implements ClassBookingService {

    private final FitnessClassService fitnessClassService;
    private final MembershipCardService membershipCardService;
    private final MemberService memberService;

    private static final long CANCEL_CUTOFF_HOURS = 2;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClassBooking bookClass(Long memberId, Long classId) {
        ClassBooking existingBooking = getOne(new LambdaQueryWrapper<ClassBooking>()
                .eq(ClassBooking::getMemberId, memberId)
                .eq(ClassBooking::getClassId, classId)
                .in(ClassBooking::getStatus, BookingStatus.BOOKED, BookingStatus.CHECKED_IN)
                .last("LIMIT 1"));

        if (existingBooking != null) {
            throw new BusinessException("已预约该课程");
        }

        if (memberService.isBookingFrozen(memberId)) {
            throw new BusinessException("预约权限已被冻结，请稍后再试");
        }

        if (!membershipCardService.canUseCard(memberId)) {
            throw new BusinessException("会员卡状态异常或已过期，请续费");
        }

        FitnessClass fitnessClass = fitnessClassService.getById(classId);
        if (fitnessClass == null) {
            throw new BusinessException("课程不存在");
        }

        if (fitnessClass.getStatus() != ClassStatus.SCHEDULED) {
            throw new BusinessException("课程不可预约");
        }

        if (fitnessClass.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("课程已开始，无法预约");
        }

        ClassBooking booking = new ClassBooking();
        booking.setMemberId(memberId);
        booking.setClassId(classId);
        booking.setBookedAt(LocalDateTime.now());

        if (fitnessClass.isFull()) {
            List<ClassBooking> waitlist = getWaitlistByClassId(classId);
            booking.setStatus(BookingStatus.CANCELLED);
            booking.setIsWaitlist(true);
            booking.setWaitlistPosition(waitlist.size() + 1);
            save(booking);
            throw new BusinessException("课程已满，已加入候补队列，当前位置: " + (waitlist.size() + 1));
        } else {
            booking.setStatus(BookingStatus.BOOKED);
            booking.setIsWaitlist(false);
            save(booking);

            fitnessClass.setCurrentEnrolled(fitnessClass.getCurrentEnrolled() + 1);
            fitnessClassService.updateById(fitnessClass);
        }

        return booking;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(Long memberId, Long classId) {
        ClassBooking booking = getOne(new LambdaQueryWrapper<ClassBooking>()
                .eq(ClassBooking::getMemberId, memberId)
                .eq(ClassBooking::getClassId, classId)
                .in(ClassBooking::getStatus, BookingStatus.BOOKED)
                .last("LIMIT 1"));

        if (booking == null) {
            throw new BusinessException("预约记录不存在");
        }

        long hoursBeforeStart = getHoursBeforeClassStart(classId);

        if (hoursBeforeStart < CANCEL_CUTOFF_HOURS) {
            booking.setStatus(BookingStatus.NO_SHOW);
            booking.setCancelledAt(LocalDateTime.now());
            updateById(booking);

            memberService.recordNoShow(memberId);

            FitnessClass fitnessClass = fitnessClassService.getById(classId);
            if (fitnessClass != null) {
                fitnessClass.setCurrentEnrolled(Math.max(0, fitnessClass.getCurrentEnrolled() - 1));
                fitnessClassService.updateById(fitnessClass);
                handleWaitlistAutoUpgrade(classId);
            }

            throw new BusinessException("开课前2小时内取消，记录为爽约");
        } else {
            booking.setStatus(BookingStatus.CANCELLED);
            booking.setCancelledAt(LocalDateTime.now());
            updateById(booking);

            FitnessClass fitnessClass = fitnessClassService.getById(classId);
            if (fitnessClass != null) {
                fitnessClass.setCurrentEnrolled(Math.max(0, fitnessClass.getCurrentEnrolled() - 1));
                fitnessClassService.updateById(fitnessClass);
                handleWaitlistAutoUpgrade(classId);
            }
        }
    }

    @Override
    public List<ClassBooking> getMyBookings(Long memberId) {
        return list(new LambdaQueryWrapper<ClassBooking>()
                .eq(ClassBooking::getMemberId, memberId)
                .eq(ClassBooking::getIsWaitlist, false)
                .orderByDesc(ClassBooking::getBookedAt));
    }

    @Override
    public List<ClassBooking> getWaitlistByClassId(Long classId) {
        return list(new LambdaQueryWrapper<ClassBooking>()
                .eq(ClassBooking::getClassId, classId)
                .eq(ClassBooking::getIsWaitlist, true)
                .orderByAsc(ClassBooking::getWaitlistPosition));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(Long memberId, Long classId) {
        ClassBooking booking = getOne(new LambdaQueryWrapper<ClassBooking>()
                .eq(ClassBooking::getMemberId, memberId)
                .eq(ClassBooking::getClassId, classId)
                .eq(ClassBooking::getStatus, BookingStatus.BOOKED)
                .last("LIMIT 1"));

        if (booking == null) {
            throw new BusinessException("预约记录不存在或已取消");
        }

        booking.setStatus(BookingStatus.CHECKED_IN);
        booking.setCheckInAt(LocalDateTime.now());
        updateById(booking);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processNoShows() {
        LocalDateTime now = LocalDateTime.now();
        
        List<ClassBooking> bookings = list(new LambdaQueryWrapper<ClassBooking>()
                .eq(ClassBooking::getStatus, BookingStatus.BOOKED)
                .exists("SELECT 1 FROM t_fitness_class fc WHERE fc.id = t_class_booking.class_id AND fc.start_time < NOW()"));

        for (ClassBooking booking : bookings) {
            booking.setStatus(BookingStatus.NO_SHOW);
            updateById(booking);
            memberService.recordNoShow(booking.getMemberId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleWaitlistAutoUpgrade(Long classId) {
        FitnessClass fitnessClass = fitnessClassService.getById(classId);
        if (fitnessClass == null) {
            return;
        }

        int remainingSlots = fitnessClass.getRemainingSlots();
        if (remainingSlots <= 0) {
            return;
        }

        List<ClassBooking> waitlist = getWaitlistByClassId(classId);
        if (waitlist.isEmpty()) {
            return;
        }

        int upgradeCount = Math.min(remainingSlots, waitlist.size());
        for (int i = 0; i < upgradeCount; i++) {
            ClassBooking booking = waitlist.get(i);
            booking.setStatus(BookingStatus.BOOKED);
            booking.setIsWaitlist(false);
            booking.setWaitlistPosition(null);
            updateById(booking);

            fitnessClass.setCurrentEnrolled(fitnessClass.getCurrentEnrolled() + 1);
        }
        fitnessClassService.updateById(fitnessClass);

        for (int i = upgradeCount; i < waitlist.size(); i++) {
            ClassBooking booking = waitlist.get(i);
            booking.setWaitlistPosition(i - upgradeCount + 1);
            updateById(booking);
        }
    }

    @Override
    public boolean canCancel(Long memberId, Long classId) {
        ClassBooking booking = getOne(new LambdaQueryWrapper<ClassBooking>()
                .eq(ClassBooking::getMemberId, memberId)
                .eq(ClassBooking::getClassId, classId)
                .eq(ClassBooking::getStatus, BookingStatus.BOOKED)
                .last("LIMIT 1"));

        if (booking == null) {
            return false;
        }

        long hoursBeforeStart = getHoursBeforeClassStart(classId);
        return hoursBeforeStart >= CANCEL_CUTOFF_HOURS;
    }

    @Override
    public long getHoursBeforeClassStart(Long classId) {
        FitnessClass fitnessClass = fitnessClassService.getById(classId);
        if (fitnessClass == null) {
            return -1;
        }

        LocalDateTime now = LocalDateTime.now();
        if (fitnessClass.getStartTime().isBefore(now)) {
            return -1;
        }

        return Duration.between(now, fitnessClass.getStartTime()).toHours();
    }
}
