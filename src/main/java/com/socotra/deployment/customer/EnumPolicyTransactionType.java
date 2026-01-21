package com.socotra.deployment.customer;

public enum EnumPolicyTransactionType {
    NEW_BUSINESS("New Business"),
    RENEWAL("Renewals"),
    ENDORSEMENT("Endorsement");

    private final String name;

    EnumPolicyTransactionType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}