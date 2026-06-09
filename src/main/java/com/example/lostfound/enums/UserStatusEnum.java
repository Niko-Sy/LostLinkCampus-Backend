package com.example.lostfound.enums;

public enum UserStatusEnum {
    DISABLED(0), ENABLED(1);

    private final int value;

    UserStatusEnum(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }
}
