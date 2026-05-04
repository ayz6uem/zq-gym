package com.zqgym.controller;

import com.zqgym.common.result.Result;
import com.zqgym.common.security.SecurityContextUtils;
import com.zqgym.entity.ClassBooking;
import com.zqgym.service.ClassBookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "预约管理", description = "课程预约相关接口")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final ClassBookingService classBookingService;

    @Operation(summary = "预约团课")
    @PostMapping("/classes/{id}/book")
    public Result<ClassBooking> bookClass(@PathVariable("id") Long classId) {
        Long userId = SecurityContextUtils.getCurrentUserId();
        ClassBooking booking = classBookingService.bookClass(userId, classId);
        return Result.success("预约成功", booking);
    }

    @Operation(summary = "取消预约")
    @DeleteMapping("/classes/{id}/book")
    public Result<Void> cancelBooking(@PathVariable("id") Long classId) {
        Long userId = SecurityContextUtils.getCurrentUserId();
        classBookingService.cancelBooking(userId, classId);
        return Result.success("取消成功");
    }

    @Operation(summary = "获取我的预约")
    @GetMapping("/bookings/mine")
    public Result<List<ClassBooking>> getMyBookings() {
        Long userId = SecurityContextUtils.getCurrentUserId();
        List<ClassBooking> bookings = classBookingService.getMyBookings(userId);
        return Result.success(bookings);
    }

    @Operation(summary = "检查是否可以取消预约")
    @GetMapping("/classes/{id}/can-cancel")
    public Result<Boolean> canCancel(@PathVariable("id") Long classId) {
        Long userId = SecurityContextUtils.getCurrentUserId();
        boolean canCancel = classBookingService.canCancel(userId, classId);
        return Result.success(canCancel);
    }

    @Operation(summary = "获取课程开始前剩余小时数")
    @GetMapping("/classes/{id}/hours-before-start")
    public Result<Long> getHoursBeforeStart(@PathVariable("id") Long classId) {
        long hours = classBookingService.getHoursBeforeClassStart(classId);
        return Result.success(hours);
    }

    @Operation(summary = "课程签到")
    @PostMapping("/classes/{id}/check-in")
    public Result<Void> checkIn(@PathVariable("id") Long classId) {
        Long userId = SecurityContextUtils.getCurrentUserId();
        classBookingService.checkIn(userId, classId);
        return Result.success("签到成功");
    }

    @Operation(summary = "获取课程候补队列")
    @GetMapping("/classes/{id}/waitlist")
    public Result<List<ClassBooking>> getWaitlist(@PathVariable("id") Long classId) {
        List<ClassBooking> waitlist = classBookingService.getWaitlistByClassId(classId);
        return Result.success(waitlist);
    }
}
