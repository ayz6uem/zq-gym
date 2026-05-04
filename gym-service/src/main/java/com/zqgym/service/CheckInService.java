package com.zqgym.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zqgym.entity.CheckInRecord;

import java.time.LocalDate;
import java.util.List;

public interface CheckInService extends IService<CheckInRecord> {

    CheckInRecord checkIn(Long memberId, String area);

    CheckInRecord checkOut(Long memberId);

    List<CheckInRecord> getMyCheckInRecords(Long memberId, LocalDate startDate, LocalDate endDate);

    Page<CheckInRecord> getCheckInRecords(Page<CheckInRecord> page, Long memberId, 
                                            LocalDate startDate, LocalDate endDate);

    long getTodayCheckInCount();

    long getDailyCheckInCount(LocalDate date);

    List<CheckInRecord> getActiveCheckIns();
}
