package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum Difficulty {

    BEGINNER("BEGINNER", "初级"),
    INTERMEDIATE("INTERMEDIATE", "中级"),
    ADVANCED("ADVANCED", "高级");

    @EnumValue
    private final String code;
    private final String description;

    Difficulty(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static Difficulty fromCode(String code) {
        for (Difficulty difficulty : values()) {
            if (difficulty.getCode().equals(code)) {
                return difficulty;
            }
        }
        return null;
    }
}
