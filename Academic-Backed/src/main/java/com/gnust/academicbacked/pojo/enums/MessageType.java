package com.gnust.academicbacked.pojo.enums;

import lombok.Getter;

@Getter
public enum MessageType {
    TEXT(1, "文本"),
    IMAGE(2, "图片"),
    SYSTEM_NOTICE(3, "系统通知");

    private final Integer code;
    private final String desc;

    MessageType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static MessageType getByCode(Integer code) {
        for (MessageType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}