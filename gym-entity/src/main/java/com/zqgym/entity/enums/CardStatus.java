package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum CardStatus {

    ACTIVE("ACTIVE", "正常"),
    EXPIRED("EXPIRED", "已过期"),
    FROZEN("FROZEN", "已冻结");

    @EnumValue
    private final String code;
    private final String description;

    CardStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static CardStatus fromCode(String code) {
        for (CardStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
