package com.zqgym.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zqgym.entity.FitnessClass;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface FitnessClassService extends IService<FitnessClass> {

    Page<FitnessClass> getClasses(Page<FitnessClass> page, Long type, Long coachId, 
                                   Long difficulty, LocalDate date);

    List<FitnessClass> getSchedule(LocalDate startDate, LocalDate endDate);

    List<FitnessClass> getTodayRecommendations();

    List<FitnessClass> getClassesByCoachAndDate(Long coachId, LocalDate date);

    void createClass(FitnessClass fitnessClass);

    void cancelClass(Long classId);

    boolean isFull(Long classId);

    int getRemainingSlots(Long classId);
}
