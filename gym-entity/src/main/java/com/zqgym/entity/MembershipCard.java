package com.zqgym.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zqgym.entity.enums.CardStatus;
import com.zqgym.entity.enums.CardType;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_membership_card")
public class MembershipCard implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String cardNo;

    private Long memberId;

    private CardType cardType;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer totalSessions;

    private Integer usedSessions;

    private Integer freezeDays;

    private LocalDate freezeStartDate;

    private CardStatus status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;

    public int getRemainingSessions() {
        if (totalSessions == null) {
            return 0;
        }
        return totalSessions - (usedSessions != null ? usedSessions : 0);
    }
}
