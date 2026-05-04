package com.zqgym.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqgym.entity.enums.BookingStatus;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_class_booking")
public class ClassBooking implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long classId;

    private Long memberId;

    private BookingStatus status;

    private LocalDateTime bookedAt;

    private LocalDateTime cancelledAt;

    private LocalDateTime checkInAt;

    private Boolean isWaitlist;

    private Integer waitlistPosition;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
