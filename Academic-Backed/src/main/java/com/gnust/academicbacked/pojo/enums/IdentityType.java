package com.gnust.academicbacked.pojo.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum IdentityType {

    UNDERGRADUATE("UNDERGRADUATE"),
    GRADUATE("GRADUATE"),
    SOCIAL("SOCIAL");

    @EnumValue
    private final String code;

    IdentityType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}