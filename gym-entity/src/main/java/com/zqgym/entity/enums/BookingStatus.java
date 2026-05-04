package com.zqgym.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum BookingStatus {

    BOOKED("BOOKED", "已预约"),
    CHECKED_IN("CHECKED_IN", "已签到"),
    CANCELLED("CANCELLED", "已取消"),
    NO_SHOW("NO_SHOW", "爽约");

    @EnumValue
    private final String code;
    private final String description;

    BookingStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static BookingStatus fromCode(String code) {
        for (BookingStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
