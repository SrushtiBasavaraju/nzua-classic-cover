package com.socotra.deployment.customer;

public enum EnumQuoteTypeMotorcycleCover {
    MOTORCYCLE_FULL_COVER_QUOTE("MotorFullCoverQuote", "FCC"),
    TPFT_QUOTE("MotorTPFTQuote", "TPF&T Variation"),
    MOTORCYCLE_TPO_QUOTE("MotorTPOQuote", "TPO Variation"),
    RESTORATION_LAID_UP_QUOTE("RestorationLaidUpQuote", "RLU Variation"),
    MOTORCYCLE_DEDICATED_COMPETITION_COVER_QUOTE("MotorDedicatedCompetitionCoverQuote", "DCC Variation"),
    MOTORCYCLE_OFFROAD_QUOTE("MotorcycleOffRoadQuote", "ORM Variation"),
    OPTIONAL_TRAILER_EXTENSION("TrailerExposureQuote", "Trailer Extension"),
    OPTIONAL_SPARE_PARTS_ACCESSORIES_EXTENSION("PartsAccessoriesLocationExposureQuote", "Spares & Accessories Extension");


    private final String value;
    private final String cover;

    EnumQuoteTypeMotorcycleCover(String value, String variation) {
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
        for (EnumQuoteTypeMotorcycleCover type : EnumQuoteTypeMotorcycleCover.values()) {
            if (type.getValue().equalsIgnoreCase(valueInput)) {
                return type.getCover();
            }
        }
        throw new IllegalArgumentException("No matching cover found for value: " + valueInput);
    }
}









