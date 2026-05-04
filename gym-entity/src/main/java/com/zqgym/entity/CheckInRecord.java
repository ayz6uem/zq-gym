package com.zqgym.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqgym.entity.enums.Area;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_check_in_record")
public class CheckInRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long memberId;

    private LocalDateTime checkInAt;

    private LocalDateTime checkOutAt;

    private Long duration;

    private Area area;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
