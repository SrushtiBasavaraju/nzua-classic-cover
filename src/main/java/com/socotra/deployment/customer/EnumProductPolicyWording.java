package com.socotra.deployment.customer;

public enum EnumProductPolicyWording {
    CLASSIC("Classic Policy Wording"),

    MOTORCYCLE("Motorcycle Policy Wording"),

    PRESTIGE("Prestige Policy Wording");

    private final String value;

    EnumProductPolicyWording(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }


    }
