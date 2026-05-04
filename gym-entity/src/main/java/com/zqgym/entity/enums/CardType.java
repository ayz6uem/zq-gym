package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum CardType {

    TIME_LIMITED("TIME_LIMITED", "限时卡"),
    SESSION_LIMITED("SESSION_LIMITED", "次卡"),
    UNLIMITED("UNLIMITED", "无限卡");

    @EnumValue
    private final String code;
    private final String description;

    CardType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static CardType fromCode(String code) {
        for (CardType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
