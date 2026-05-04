package com.zqgym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqgym.common.result.Result;
import com.zqgym.entity.FitnessClass;
import com.zqgym.service.FitnessClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "课程管理", description = "团课相关接口")
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassController {

    private final FitnessClassService fitnessClassService;

    @Operation(summary = "获取课程列表")
    @GetMapping
    public Result<Page<FitnessClass>> getClasses(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long type,
            @RequestParam(required = false) Long coachId,
            @RequestParam(required = false) Long difficulty,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        Page<FitnessClass> page = new Page<>(current, size);
        Page<FitnessClass> result = fitnessClassService.getClasses(page, type, coachId, difficulty, date);
        return Result.success(result);
    }

    @Operation(summary = "获取课程日历")
    @GetMapping("/schedule")
    public Result<List<FitnessClass>> getSchedule(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<FitnessClass> classes = fitnessClassService.getSchedule(startDate, endDate);
        return Result.success(classes);
    }

    @Operation(summary = "获取今日推荐课程")
    @GetMapping("/today")
    public Result<List<FitnessClass>> getTodayRecommendations() {
        List<FitnessClass> classes = fitnessClassService.getTodayRecommendations();
        return Result.success(classes);
    }

    @Operation(summary = "获取课程详情")
    @GetMapping("/{id}")
    public Result<FitnessClass> getClassById(@PathVariable Long id) {
        FitnessClass fitnessClass = fitnessClassService.getById(id);
        if (fitnessClass == null) {
            return Result.error("课程不存在");
        }
        return Result.success(fitnessClass);
    }

    @Operation(summary = "创建课程（管理员）")
    @PostMapping
    public Result<FitnessClass> createClass(@RequestBody FitnessClass fitnessClass) {
        fitnessClassService.createClass(fitnessClass);
        return Result.success("创建成功", fitnessClass);
    }

    @Operation(summary = "取消课程（管理员）")
    @DeleteMapping("/{id}")
    public Result<Void> cancelClass(@PathVariable Long id) {
        fitnessClassService.cancelClass(id);
        return Result.success("取消成功");
    }

    @Operation(summary = "检查课程是否满员")
    @GetMapping("/{id}/is-full")
    public Result<Boolean> isClassFull(@PathVariable Long id) {
        boolean isFull = fitnessClassService.isFull(id);
        return Result.success(isFull);
    }

    @Operation(summary = "获取课程剩余名额")
    @GetMapping("/{id}/remaining")
    public Result<Integer> getRemainingSlots(@PathVariable Long id) {
        int remaining = fitnessClassService.getRemainingSlots(id);
        return Result.success(remaining);
    }
}
