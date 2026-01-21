package com.socotra.deployment.customer;

public enum EnumQuoteTypeClassicCover {
    CLASSIC_FULL_COVER_QUOTE("ClassicFullCoverQuote", "FCC"),
    TPFT_QUOTE("TPFTQuote", "TPF&T Variation"),
    CCTPO_QUOTE("CCTPOQuote", "TPO Variation"),
    RESTORATION_LAID_UP_QUOTE("RestorationLaidUpQuote", "RLU Variation"),
    CC_ROAD_RACE_RALLY_QUOTE("CCRoadRaceRallyQuote", "RRC Variation"),
    CC_DEDICATED_COMPETITION_COVER_QUOTE("CCDedicatedCompetitionCoverQuote", "DCC Variation"),
    KART_COVER_QUOTE("KartCoverQuote", "KART Variation"),
    OPTIONAL_TRAILER_EXTENSION("TrailerExposureQuote", "Trailer Extension"),
    OPTIONAL_SPARE_PARTS_EXTENSION("PartsAccessoriesLocationExposureQuote", "Spares & Accessories Extension");

    private final String value;
    private final String cover;

    EnumQuoteTypeClassicCover(String value, String variation) {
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
        for (EnumQuoteTypeClassicCover type : EnumQuoteTypeClassicCover.values()) {
            if (type.getValue().equalsIgnoreCase(valueInput)) {
                return type.getCover();
            }
        }
        throw new IllegalArgumentException("No matching cover found for value: " + valueInput);
    }
}
