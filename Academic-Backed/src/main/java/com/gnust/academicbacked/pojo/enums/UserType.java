package com.gnust.academicbacked.pojo.enums;

// 教师和家长
public enum UserType {

    TEACHER("TEACHER"),
    PARENT("PARENT");

    private String type;

    UserType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public static UserType getUserType(String type) {
        for (UserType userType : UserType.values()) {
            if (userType.getType().equals(type)) {
                return userType;
            }
        }
        return null;
    }

}
