package com.binus.legacystore;

public enum CustomerType {
    REGULAR(1),
    MEMBER(2),
    VIP(3),
    CORPORATE(4);

    private final int code;

    CustomerType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static CustomerType fromCode(int code) {
        for (CustomerType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown customer type code: " + code);
    }
}
