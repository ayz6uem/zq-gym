package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum TimeSlotStatus {

    AVAILABLE("AVAILABLE", "可预约"),
    BOOKED("BOOKED", "已预约"),
    BLOCKED("BLOCKED", "不可预约");

    @EnumValue
    private final String code;
    private final String description;

    TimeSlotStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static TimeSlotStatus fromCode(String code) {
        for (TimeSlotStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
