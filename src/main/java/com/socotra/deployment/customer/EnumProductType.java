package com.socotra.deployment.customer;

public enum EnumProductType {
    CLASSIC("ClassicCover"),

    MOTORCYCLE("MotorcycleCover"),

    PRESTIGE("PrestigeCover");

    private final String value;

    EnumProductType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
