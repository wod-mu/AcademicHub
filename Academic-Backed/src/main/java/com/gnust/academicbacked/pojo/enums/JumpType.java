package com.gnust.academicbacked.pojo.enums;

public enum JumpType {
    MINI_PROGRAM(1),
    H5(2),
    NO_JUMP(3);

    private final int value;

    JumpType(int value) {
        this.value = value;
    }

    public static JumpType fromValue(int value) {
        for (JumpType type : values()) {
            if (type.value == value) {
                return type;
            }
        }
        return null;
    }

    public Integer getValue() {
        return value;
    }
}
