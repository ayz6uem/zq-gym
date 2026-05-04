package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum MemberStatus {

    ACTIVE("ACTIVE", "正常"),
    EXPIRED("EXPIRED", "已过期"),
    FROZEN("FROZEN", "已冻结"),
    SUSPENDED("SUSPENDED", "已停用");

    @EnumValue
    private final String code;
    private final String description;

    MemberStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static MemberStatus fromCode(String code) {
        for (MemberStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
