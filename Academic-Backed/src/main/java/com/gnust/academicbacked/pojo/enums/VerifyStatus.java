package com.gnust.academicbacked.pojo.enums;

import lombok.Getter;

@Getter
public enum VerifyStatus {
    PENDING("PENDING"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED");

    private String status;

    VerifyStatus(String status) {
        this.status = status;
    }
}
