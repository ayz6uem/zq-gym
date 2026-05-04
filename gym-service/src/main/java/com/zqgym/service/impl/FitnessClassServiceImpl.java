package com.zqgym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqgym.common.exception.BusinessException;
import com.zqgym.dao.mapper.FitnessClassMapper;
import com.zqgym.entity.FitnessClass;
import com.zqgym.entity.enums.ClassStatus;
import com.zqgym.service.FitnessClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FitnessClassServiceImpl extends ServiceImpl<FitnessClassMapper, FitnessClass> 
        implements FitnessClassService {

    @Override
    public Page<FitnessClass> getClasses(Page<FitnessClass> page, Long type, Long coachId, 
                                           Long difficulty, LocalDate date) {
        LambdaQueryWrapper<FitnessClass> wrapper = new LambdaQueryWrapper<>();
        
        if (type != null) {
            wrapper.eq(FitnessClass::getType, type);
        }
        if (coachId != null) {
            wrapper.eq(FitnessClass::getCoachId, coachId);
        }
        if (difficulty != null) {
            wrapper.eq(FitnessClass::getDifficulty, difficulty);
        }
        if (date != null) {
            LocalDateTime startOfDay = date.atStartOfDay();
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
            wrapper.between(FitnessClass::getStartTime, startOfDay, endOfDay);
        }
        
        wrapper.orderByAsc(FitnessClass::getStartTime);
        
        return page(page, wrapper);
    }

    @Override
    @Cacheable(value = "classSchedule", key = "#startDate + '-' + #endDate")
    public List<FitnessClass> getSchedule(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        
        return list(new LambdaQueryWrapper<FitnessClass>()
                .between(FitnessClass::getStartTime, start, end)
                .orderByAsc(FitnessClass::getStartTime));
    }

    @Override
    public List<FitnessClass> getTodayRecommendations() {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);
        
        return list(new LambdaQueryWrapper<FitnessClass>()
                .eq(FitnessClass::getStatus, ClassStatus.SCHEDULED)
                .between(FitnessClass::getStartTime, startOfDay, endOfDay)
                .orderByAsc(FitnessClass::getStartTime)
                .last("LIMIT 10"));
    }

    @Override
    public List<FitnessClass> getClassesByCoachAndDate(Long coachId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        return list(new LambdaQueryWrapper<FitnessClass>()
                .eq(FitnessClass::getCoachId, coachId)
                .between(FitnessClass::getStartTime, startOfDay, endOfDay)
                .orderByAsc(FitnessClass::getStartTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createClass(FitnessClass fitnessClass) {
        if (fitnessClass.getStartTime().isAfter(fitnessClass.getEndTime())) {
            throw new BusinessException("开始时间不能晚于结束时间");
        }
        if (fitnessClass.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("开始时间不能早于当前时间");
        }
        
        fitnessClass.setStatus(ClassStatus.SCHEDULED);
        fitnessClass.setCurrentEnrolled(0);
        save(fitnessClass);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelClass(Long classId) {
        FitnessClass fitnessClass = getById(classId);
        if (fitnessClass == null) {
            throw new BusinessException("课程不存在");
        }
        if (fitnessClass.getStatus() != ClassStatus.SCHEDULED) {
            throw new BusinessException("课程不可取消");
        }
        
        fitnessClass.setStatus(ClassStatus.CANCELLED);
        updateById(fitnessClass);
    }

    @Override
    public boolean isFull(Long classId) {
        FitnessClass fitnessClass = getById(classId);
        if (fitnessClass == null) {
            return true;
        }
        return fitnessClass.isFull();
    }

    @Override
    public int getRemainingSlots(Long classId) {
        FitnessClass fitnessClass = getById(classId);
        if (fitnessClass == null) {
            return 0;
        }
        return fitnessClass.getRemainingSlots();
    }
}
