package com.gnust.academicbacked.pojo.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum TeachingMethod {

    ONLINE("ONLINE", "ONLINE"),
    OFFLINE("OFFLINE", "OFFLINE");

    @EnumValue
    private final String code;

    @JsonValue
    private final String description;

    TeachingMethod(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static TeachingMethod getByCode(String code) {
        for (TeachingMethod method : values()) {
            if (method.getCode().equals(code)) {
                return method;
            }
        }
        return null;
    }
}