package com.socotra.deployment.customer;

public enum EnumPolicyTypePrestigeCover {
    PRESTIGE_FULL_COVER_QUOTE("PrestigeFullCoverPolicy", "FCC"),
    PCTPO_QUOTE("PCTPOPolicy", "TPO Variation"),
    RESTORATION_LAID_UP_QUOTE("RestorationLaidUpPolicy", "RLU Variation"),
    ROAD_RACE_RALLY_QUOTE("RoadRaceRallyPolicy", "RRC Variation"),
    PC_DEDICATED_COMPETITION_COVER_QUOTE("DedicatedCompetitionCoverPolicy", "DCC Variation"),
    OPTIONAL_TRAILER_EXTENSION("TrailerExposurePolicy", "Trailer Extension"),
    OPTIONAL_SPARE_PARTS_ACCESSORIES_EXTENSION("PartsAccessoriesLocationExposurePolicy", "Spares & Accessories Extension");

    private final String value;
    private final String cover;

    EnumPolicyTypePrestigeCover(String value, String variation) {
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
        for (EnumPolicyTypePrestigeCover type : EnumPolicyTypePrestigeCover.values()) {
            if (type.getValue().equalsIgnoreCase(valueInput)) {
                return type.getCover();
            }
        }
        throw new IllegalArgumentException("No matching cover found for value: " + valueInput);
    }
}

