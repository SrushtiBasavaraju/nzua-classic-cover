package com.socotra.deployment.customer;

public enum EnumQuoteTypePrestigeCover {
    PRESTIGE_FULL_COVER_QUOTE("PrestigeFullCoverQuote", "FCC"),
    PCTPO_QUOTE("PCTPOQuote", "TPO Variation"),
    RESTORATION_LAID_UP_QUOTE("RestorationLaidUpQuote", "RLU Variation"),
    ROAD_RACE_RALLY_QUOTE("RoadRaceRallyQuote", "RRC Variation"),
    PC_DEDICATED_COMPETITION_COVER_QUOTE("DedicatedCompetitionCoverQuote", "DCC Variation"),
    OPTIONAL_TRAILER_EXTENSION("TrailerExposureQuote", "Trailer Extension"),
    OPTIONAL_SPARE_PARTS_ACCESSORIES_EXTENSION("PartsAccessoriesLocationExposureQuote", "Spares & Accessories Extension");

    private final String value;
    private final String cover;

    EnumQuoteTypePrestigeCover(String value, String variation) {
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
        for (EnumQuoteTypePrestigeCover type : EnumQuoteTypePrestigeCover.values()) {
            if (type.getValue().equalsIgnoreCase(valueInput)) {
                return type.getCover();
            }
        }
        throw new IllegalArgumentException("No matching cover found for value: " + valueInput);
    }
}

