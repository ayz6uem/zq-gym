package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum PTSessionStatus {

    SCHEDULED("SCHEDULED", "已预约"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消"),
    NO_SHOW("NO_SHOW", "爽约");

    @EnumValue
    private final String code;
    private final String description;

    PTSessionStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PTSessionStatus fromCode(String code) {
        for (PTSessionStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
