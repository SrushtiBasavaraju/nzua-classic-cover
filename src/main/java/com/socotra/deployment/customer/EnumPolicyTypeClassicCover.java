package com.socotra.deployment.customer;

public enum EnumPolicyTypeClassicCover {
    CLASSIC_FULL_COVER_POLICY("ClassicFullCoverPolicy", "FCC"),
    TPFT_POLICY("TPFTPolicy", "TPF&T Variation"),
    CCTPO_POLICY("CCTPOPolicy", "TPO Variation"),
    RESTORATION_LAID_UP_POLICY("RestorationLaidUpPolicy", "RLU Variation"),
    CC_ROAD_RACE_RALLY_POLICY("CCRoadRaceRallyPolicy", "RRC Variation"),
    CC_DEDICATED_COMPETITION_COVER_POLICY("CCDedicatedCompetitionCoverPolicy", "DCC Variation"),
    KART_COVER_POLICY("KartCoverPolicy", "KART Variation"),
    OPTIONAL_TRAILER_EXTENSION("TrailerExposurePolicy", "Trailer Extension"),
    OPTIONAL_SPARE_PARTS_EXTENSION("PartsAccessoriesLocationExposurePolicy", "Spares & Accessories Extension");

    private final String value;
    private final String cover;

    EnumPolicyTypeClassicCover(String value, String variation) {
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
        for (EnumPolicyTypeClassicCover type : EnumPolicyTypeClassicCover.values()) {
            if (type.getValue().equalsIgnoreCase(valueInput)) {
                return type.getCover();
            }
        }
        throw new IllegalArgumentException("No matching cover found for value: " + valueInput);
    }
}
