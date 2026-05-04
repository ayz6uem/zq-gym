package com.zqgym.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqgym.entity.enums.PTSessionStatus;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_pt_session")
public class PTSession implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long trainingId;

    private Long memberId;

    private Long coachId;

    private LocalDateTime scheduledAt;

    private Integer duration;

    private PTSessionStatus status;

    private String coachNotes;

    private String exercises;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
