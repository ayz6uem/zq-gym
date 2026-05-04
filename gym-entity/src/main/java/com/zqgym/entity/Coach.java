package com.zqgym.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqgym.entity.enums.CoachStatus;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_coach")
public class Coach implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String gender;

    private String phone;

    private String email;

    private String password;

    private String avatar;

    private String certifications;

    private String specialties;

    private BigDecimal rating;

    private Integer totalSessions;

    private CoachStatus status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
