package com.zqgym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqgym.common.result.Result;
import com.zqgym.common.security.SecurityContextUtils;
import com.zqgym.entity.CheckInRecord;
import com.zqgym.service.CheckInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "签到管理", description = "签到签退相关接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    @Operation(summary = "签到")
    @PostMapping("/checkin")
    public Result<CheckInRecord> checkIn(@RequestParam(defaultValue = "GYM") String area) {
        Long userId = SecurityContextUtils.getCurrentUserId();
        CheckInRecord record = checkInService.checkIn(userId, area);
        return Result.success("签到成功", record);
    }

    @Operation(summary = "签退")
    @PostMapping("/checkout")
    public Result<CheckInRecord> checkOut() {
        Long userId = SecurityContextUtils.getCurrentUserId();
        CheckInRecord record = checkInService.checkOut(userId);
        return Result.success("签退成功", record);
    }

    @Operation(summary = "获取我的签到记录")
    @GetMapping("/checkin/mine")
    public Result<List<CheckInRecord>> getMyCheckInRecords(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = SecurityContextUtils.getCurrentUserId();
        List<CheckInRecord> records = checkInService.getMyCheckInRecords(userId, startDate, endDate);
        return Result.success(records);
    }

    @Operation(summary = "获取所有签到记录（管理员）")
    @GetMapping("/checkin/records")
    public Result<Page<CheckInRecord>> getCheckInRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        Page<CheckInRecord> page = new Page<>(current, size);
        Page<CheckInRecord> result = checkInService.getCheckInRecords(page, memberId, startDate, endDate);
        return Result.success(result);
    }

    @Operation(summary = "获取今日签到人数")
    @GetMapping("/checkin/today-count")
    public Result<Long> getTodayCheckInCount() {
        long count = checkInService.getTodayCheckInCount();
        return Result.success(count);
    }

    @Operation(summary = "获取指定日期签到人数")
    @GetMapping("/checkin/daily-count")
    public Result<Long> getDailyCheckInCount(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        long count = checkInService.getDailyCheckInCount(date);
        return Result.success(count);
    }

    @Operation(summary = "获取当前活跃签到（未签退）")
    @GetMapping("/checkin/active")
    public Result<List<CheckInRecord>> getActiveCheckIns() {
        List<CheckInRecord> records = checkInService.getActiveCheckIns();
        return Result.success(records);
    }
}
