package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum PTStatus {

    ACTIVE("ACTIVE", "进行中"),
    COMPLETED("COMPLETED", "已完成"),
    EXPIRED("EXPIRED", "已过期");

    @EnumValue
    private final String code;
    private final String description;

    PTStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PTStatus fromCode(String code) {
        for (PTStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
