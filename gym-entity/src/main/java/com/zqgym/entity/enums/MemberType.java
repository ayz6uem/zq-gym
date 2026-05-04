package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum MemberType {

    SINGLE("SINGLE", "个人会员"),
    COUPLE("COUPLE", "情侣会员"),
    FAMILY("FAMILY", "家庭会员"),
    STUDENT("STUDENT", "学生会员"),
    CORPORATE("CORPORATE", "企业会员");

    @EnumValue
    private final String code;
    private final String description;

    MemberType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static MemberType fromCode(String code) {
        for (MemberType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
