package com.socotra.deployment.customer;

public enum EnumPolicyTypeMotorcycleCover {
    MOTORCYCLE_FULL_COVER_QUOTE("MotorFullCoverPolicy", "FCC"),
    TPFT_QUOTE("MotorTPFTPolicy", "TPF&T Variation"),
    MOTORCYCLE_TPO_QUOTE("MotorTPOPolicy", "TPO Variation"),
    RESTORATION_LAID_UP_QUOTE("RestorationLaidUpPolicy", "RLU Variation"),
    MOTORCYCLE_DEDICATED_COMPETITION_COVER_QUOTE("MotorDedicatedCompetitionCoverPolicy", "DCC Variation"),
    MOTORCYCLE_OFFROAD_QUOTE("MotorcycleOffRoadPolicy", "ORM Variation"),
    OPTIONAL_TRAILER_EXTENSION("TrailerExposurePolicy", "Trailer Extension"),
    OPTIONAL_SPARE_PARTS_ACCESSORIES_EXTENSION("PartsAccessoriesLocationExposurePolicy", "Spares & Accessories Extension");


    private final String value;
    private final String cover;

    EnumPolicyTypeMotorcycleCover(String value, String variation) {
        this.value = value;
        this.cover = variation;
    }

    public String getValue() {
        return value;
    }

    public String getCover() {
        return cover;
    }

    public static String getCoverByValue(String valueInput) {
        for (EnumPolicyTypeMotorcycleCover type : EnumPolicyTypeMotorcycleCover.values()) {
            if (type.getValue().equalsIgnoreCase(valueInput)) {
                return type.getCover();
            }
        }
        throw new IllegalArgumentException("No matching cover found for value: " + valueInput);
    }
}









