package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum CoachStatus {

    ACTIVE("ACTIVE", "在职"),
    OFF_DUTY("OFF_DUTY", "休息"),
    LEAVE("LEAVE", "请假");

    @EnumValue
    private final String code;
    private final String description;

    CoachStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static CoachStatus fromCode(String code) {
        for (CoachStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
