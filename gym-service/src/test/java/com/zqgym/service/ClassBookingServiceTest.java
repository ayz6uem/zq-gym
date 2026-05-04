package com.zqgym.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqgym.common.exception.BusinessException;
import com.zqgym.dao.mapper.ClassBookingMapper;
import com.zqgym.entity.ClassBooking;
import com.zqgym.entity.FitnessClass;
import com.zqgym.entity.Member;
import com.zqgym.entity.MembershipCard;
import com.zqgym.entity.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("课程预约服务测试")
class ClassBookingServiceTest {

    @Mock
    private ClassBookingMapper classBookingMapper;

    @Mock
    private FitnessClassService fitnessClassService;

    @Mock
    private MembershipCardService membershipCardService;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private com.zqgym.service.impl.ClassBookingServiceImpl classBookingService;

    private Member testMember;
    private FitnessClass testClass;
    private MembershipCard testCard;

    @BeforeEach
    void setUp() {
        testMember = new Member();
        testMember.setId(1L);
        testMember.setName("张三");
        testMember.setStatus(MemberStatus.ACTIVE);
        testMember.setNoShowCount(0);

        testClass = new FitnessClass();
        testClass.setId(1L);
        testClass.setName("瑜伽课");
        testClass.setType(ClassType.YOGA);
        testClass.setMaxCapacity(10);
        testClass.setCurrentEnrolled(0);
        testClass.setStartTime(LocalDateTime.now().plusHours(3));
        testClass.setEndTime(LocalDateTime.now().plusHours(4));
        testClass.setStatus(ClassStatus.SCHEDULED);

        testCard = new MembershipCard();
        testCard.setId(1L);
        testCard.setMemberId(1L);
        testCard.setStatus(CardStatus.ACTIVE);
        testCard.setCardType(CardType.TIME_LIMITED);
        testCard.setStartDate(LocalDate.now());
        testCard.setEndDate(LocalDate.now().plusDays(30));
    }

    @Test
    @DisplayName("测试课程预约成功")
    void testBookClass_Success() {
        when(classBookingMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(memberService.isBookingFrozen(anyLong())).thenReturn(false);
        when(membershipCardService.canUseCard(anyLong())).thenReturn(true);
        when(fitnessClassService.getById(anyLong())).thenReturn(testClass);
        when(classBookingMapper.insert(any(ClassBooking.class))).thenReturn(1);
        when(fitnessClassService.updateById(any(FitnessClass.class))).thenReturn(true);

        ClassBooking booking = classBookingService.bookClass(1L, 1L);

        assertNotNull(booking);
        assertEquals(1L, booking.getMemberId());
        assertEquals(1L, booking.getClassId());
        assertEquals(BookingStatus.BOOKED, booking.getStatus());
        verify(classBookingMapper, times(1)).insert(any(ClassBooking.class));
    }

    @Test
    @DisplayName("测试课程预约 - 已预约过")
    void testBookClass_AlreadyBooked() {
        ClassBooking existingBooking = new ClassBooking();
        existingBooking.setId(1L);
        existingBooking.setStatus(BookingStatus.BOOKED);

        when(classBookingMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingBooking);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> classBookingService.bookClass(1L, 1L));
        
        assertEquals("已预约该课程", exception.getMessage());
    }

    @Test
    @DisplayName("测试课程预约 - 会员卡异常")
    void testBookClass_CardNotUsable() {
        when(classBookingMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(memberService.isBookingFrozen(anyLong())).thenReturn(false);
        when(membershipCardService.canUseCard(anyLong())).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> classBookingService.bookClass(1L, 1L));
        
        assertEquals("会员卡状态异常或已过期，请续费", exception.getMessage());
    }

    @Test
    @DisplayName("测试课程预约 - 课程满员加入候补")
    void testBookClass_FullAndWaitlist() {
        testClass.setMaxCapacity(10);
        testClass.setCurrentEnrolled(10);

        when(classBookingMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(memberService.isBookingFrozen(anyLong())).thenReturn(false);
        when(membershipCardService.canUseCard(anyLong())).thenReturn(true);
        when(fitnessClassService.getById(anyLong())).thenReturn(testClass);
        when(classBookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());
        when(classBookingMapper.insert(any(ClassBooking.class))).thenReturn(1);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> classBookingService.bookClass(1L, 1L));
        
        assertTrue(exception.getMessage().contains("课程已满，已加入候补队列"));
    }

    @Test
    @DisplayName("测试取消预约 - 开课前2小时外")
    void testCancelBooking_BeforeCutoff() {
        ClassBooking booking = new ClassBooking();
        booking.setId(1L);
        booking.setMemberId(1L);
        booking.setClassId(1L);
        booking.setStatus(BookingStatus.BOOKED);

        testClass.setStartTime(LocalDateTime.now().plusHours(3));

        when(classBookingMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(booking);
        when(fitnessClassService.getById(anyLong())).thenReturn(testClass);
        when(classBookingMapper.updateById(any(ClassBooking.class))).thenReturn(1);
        when(fitnessClassService.updateById(any(FitnessClass.class))).thenReturn(true);

        assertDoesNotThrow(() -> classBookingService.cancelBooking(1L, 1L));
        verify(memberService, never()).recordNoShow(anyLong());
    }

    @Test
    @DisplayName("测试取消预约 - 开课前2小时内（爽约）")
    void testCancelBooking_AfterCutoff() {
        ClassBooking booking = new ClassBooking();
        booking.setId(1L);
        booking.setMemberId(1L);
        booking.setClassId(1L);
        booking.setStatus(BookingStatus.BOOKED);

        testClass.setStartTime(LocalDateTime.now().plusHours(1));

        when(classBookingMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(booking);
        when(fitnessClassService.getById(anyLong())).thenReturn(testClass);
        when(classBookingMapper.updateById(any(ClassBooking.class))).thenReturn(1);
        when(fitnessClassService.updateById(any(FitnessClass.class))).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, 
            () -> classBookingService.cancelBooking(1L, 1L));
        
        assertEquals("开课前2小时内取消，记录为爽约", exception.getMessage());
        verify(memberService, times(1)).recordNoShow(1L);
    }

    @Test
    @DisplayName("测试候补队列自动替补")
    void testHandleWaitlistAutoUpgrade() {
        testClass.setMaxCapacity(10);
        testClass.setCurrentEnrolled(9);

        ClassBooking waitlist1 = new ClassBooking();
        waitlist1.setId(1L);
        waitlist1.setMemberId(2L);
        waitlist1.setIsWaitlist(true);
        waitlist1.setWaitlistPosition(1);

        ClassBooking waitlist2 = new ClassBooking();
        waitlist2.setId(2L);
        waitlist2.setMemberId(3L);
        waitlist2.setIsWaitlist(true);
        waitlist2.setWaitlistPosition(2);

        List<ClassBooking> waitlist = new ArrayList<>();
        waitlist.add(waitlist1);
        waitlist.add(waitlist2);

        when(fitnessClassService.getById(anyLong())).thenReturn(testClass);
        when(classBookingMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(waitlist);
        when(classBookingMapper.updateById(any(ClassBooking.class))).thenReturn(1);
        when(fitnessClassService.updateById(any(FitnessClass.class))).thenReturn(true);

        classBookingService.handleWaitlistAutoUpgrade(1L);

        verify(classBookingMapper, times(3)).updateById(any(ClassBooking.class));
        assertFalse(waitlist1.getIsWaitlist());
        assertEquals(1, waitlist2.getWaitlistPosition());
    }

    @Test
    @DisplayName("测试获取课程开始前小时数")
    void testGetHoursBeforeClassStart() {
        testClass.setStartTime(LocalDateTime.now().plusHours(5));
        when(fitnessClassService.getById(anyLong())).thenReturn(testClass);

        long hours = classBookingService.getHoursBeforeClassStart(1L);

        assertTrue(hours >= 4 && hours <= 5);
    }

    @Test
    @DisplayName("测试课程已开始，返回-1")
    void testGetHoursBeforeClassStart_ClassStarted() {
        testClass.setStartTime(LocalDateTime.now().minusHours(1));
        when(fitnessClassService.getById(anyLong())).thenReturn(testClass);

        long hours = classBookingService.getHoursBeforeClassStart(1L);

        assertEquals(-1, hours);
    }
}
