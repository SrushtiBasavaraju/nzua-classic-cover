package com.socotra.deployment.customer;

public enum QuickQuoteAccountType {
    PERSON("person"),
    ORGANIZATION("organisation");

    private final String value;

    QuickQuoteAccountType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
