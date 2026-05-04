package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum Area {

    GYM("GYM", "健身房"),
    POOL("POOL", "泳池"),
    STUDIO("STUDIO", "操房"),
    SAUNA("SAUNA", "桑拿房");

    @EnumValue
    private final String code;
    private final String description;

    Area(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static Area fromCode(String code) {
        for (Area area : values()) {
            if (area.getCode().equals(code)) {
                return area;
            }
        }
        return null;
    }
}
