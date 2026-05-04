package com.zqgym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zqgym.entity.ClassBooking;

import java.util.List;

public interface ClassBookingService extends IService<ClassBooking> {

    ClassBooking bookClass(Long memberId, Long classId);

    void cancelBooking(Long memberId, Long classId);

    List<ClassBooking> getMyBookings(Long memberId);

    List<ClassBooking> getWaitlistByClassId(Long classId);

    void checkIn(Long memberId, Long classId);

    void processNoShows();

    void handleWaitlistAutoUpgrade(Long classId);

    boolean canCancel(Long memberId, Long classId);

    long getHoursBeforeClassStart(Long classId);
}
