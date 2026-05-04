package com.zqgym.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqgym.entity.enums.PTStatus;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_personal_training")
public class PersonalTraining implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId;

    private Long coachId;

    private Integer packageSessions;

    private Integer completedSessions;

    private PTStatus status;

    private String goals;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal price;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public int getRemainingSessions() {
        if (packageSessions == null) {
            return 0;
        }
        return packageSessions - (completedSessions != null ? completedSessions : 0);
    }
}
