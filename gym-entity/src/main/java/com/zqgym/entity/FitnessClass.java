package com.zqgym.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqgym.entity.enums.ClassStatus;
import com.zqgym.entity.enums.ClassType;
import com.zqgym.entity.enums.Difficulty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_fitness_class")
public class FitnessClass implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private ClassType type;

    private String description;

    private Long coachId;

    @TableField(exist = false)
    private String coachName;

    private String room;

    private Integer maxCapacity;

    private Integer currentEnrolled;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Difficulty difficulty;

    private String recurrence;

    private ClassStatus status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public boolean isFull() {
        return currentEnrolled != null && maxCapacity != null 
                && currentEnrolled >= maxCapacity;
    }

    public int getRemainingSlots() {
        if (maxCapacity == null || currentEnrolled == null) {
            return 0;
        }
        return maxCapacity - currentEnrolled;
    }
}
