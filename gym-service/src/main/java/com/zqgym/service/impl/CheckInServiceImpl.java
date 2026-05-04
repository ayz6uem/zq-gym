package com.zqgym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqgym.common.exception.BusinessException;
import com.zqgym.dao.mapper.CheckInRecordMapper;
import com.zqgym.entity.CheckInRecord;
import com.zqgym.entity.enums.Area;
import com.zqgym.service.CheckInService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckInServiceImpl extends ServiceImpl<CheckInRecordMapper, CheckInRecord> 
        implements CheckInService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckInRecord checkIn(Long memberId, String area) {
        CheckInRecord activeCheckIn = getOne(new LambdaQueryWrapper<CheckInRecord>()
                .eq(CheckInRecord::getMemberId, memberId)
                .isNull(CheckInRecord::getCheckOutAt)
                .last("LIMIT 1"));

        if (activeCheckIn != null) {
            throw new BusinessException("已有未签退的签到记录，请先签退");
        }

        CheckInRecord record = new CheckInRecord();
        record.setMemberId(memberId);
        record.setCheckInAt(LocalDateTime.now());
        record.setArea(Area.valueOf(area));
        save(record);

        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckInRecord checkOut(Long memberId) {
        CheckInRecord activeCheckIn = getOne(new LambdaQueryWrapper<CheckInRecord>()
                .eq(CheckInRecord::getMemberId, memberId)
                .isNull(CheckInRecord::getCheckOutAt)
                .last("LIMIT 1"));

        if (activeCheckIn == null) {
            throw new BusinessException("没有找到签到记录");
        }

        LocalDateTime checkOutAt = LocalDateTime.now();
        activeCheckIn.setCheckOutAt(checkOutAt);
        
        long durationMinutes = Duration.between(activeCheckIn.getCheckInAt(), checkOutAt).toMinutes();
        activeCheckIn.setDuration(durationMinutes);

        updateById(activeCheckIn);
        return activeCheckIn;
    }

    @Override
    public List<CheckInRecord> getMyCheckInRecords(Long memberId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<CheckInRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckInRecord::getMemberId, memberId);
        
        if (startDate != null) {
            wrapper.ge(CheckInRecord::getCheckInAt, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(CheckInRecord::getCheckInAt, endDate.atTime(LocalTime.MAX));
        }
        
        wrapper.orderByDesc(CheckInRecord::getCheckInAt);
        
        return list(wrapper);
    }

    @Override
    public Page<CheckInRecord> getCheckInRecords(Page<CheckInRecord> page, Long memberId, 
                                                    LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<CheckInRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (memberId != null) {
            wrapper.eq(CheckInRecord::getMemberId, memberId);
        }
        if (startDate != null) {
            wrapper.ge(CheckInRecord::getCheckInAt, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(CheckInRecord::getCheckInAt, endDate.atTime(LocalTime.MAX));
        }
        
        wrapper.orderByDesc(CheckInRecord::getCheckInAt);
        
        return page(page, wrapper);
    }

    @Override
    public long getTodayCheckInCount() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        
        return count(new LambdaQueryWrapper<CheckInRecord>()
                .between(CheckInRecord::getCheckInAt, startOfDay, endOfDay));
    }

    @Override
    public long getDailyCheckInCount(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        return count(new LambdaQueryWrapper<CheckInRecord>()
                .between(CheckInRecord::getCheckInAt, startOfDay, endOfDay));
    }

    @Override
    public List<CheckInRecord> getActiveCheckIns() {
        return list(new LambdaQueryWrapper<CheckInRecord>()
                .isNull(CheckInRecord::getCheckOutAt)
                .orderByDesc(CheckInRecord::getCheckInAt));
    }
}
