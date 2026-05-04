package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum ClassType {

    YOGA("YOGA", "瑜伽"),
    PILATES("PILATES", "普拉提"),
    SPINNING("SPINNING", "动感单车"),
    CROSSFIT("CROSSFIT", "混合健身"),
    DANCE("DANCE", "舞蹈"),
    KICKBOXING("KICKBOXING", "搏击"),
    ZUMBA("ZUMBA", "尊巴"),
    BODY_PUMP("BODY_PUMP", "杠铃操");

    @EnumValue
    private final String code;
    private final String description;

    ClassType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static ClassType fromCode(String code) {
        for (ClassType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
