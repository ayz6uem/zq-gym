package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum ClassStatus {

    SCHEDULED("SCHEDULED", "已排课"),
    ONGOING("ONGOING", "进行中"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消");

    @EnumValue
    private final String code;
    private final String description;

    ClassStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static ClassStatus fromCode(String code) {
        for (ClassStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
