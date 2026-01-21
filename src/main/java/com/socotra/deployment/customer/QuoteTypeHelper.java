package com.socotra.deployment.customer;

public class QuoteTypeHelper {
    public static String getClassicCoverQuoteType(ClassicVehicleExposureQuote exp) {
        if (exp.classicFullCover() != null) return exp.classicFullCover().type();
        if (exp.TPFT() != null) return exp.TPFT().type();
        if (exp.CCTPO() != null) return exp.CCTPO().type();
        if (exp.restorationLaidUp() != null) return exp.restorationLaidUp().type();
        if (exp.CCRoadRaceRally() != null) return exp.CCRoadRaceRally().type();
        if (exp.CCDedicatedCompetitionCover() != null) return exp.CCDedicatedCompetitionCover().type();
        if (exp.kartCover() != null) return exp.kartCover().type();

        throw new IllegalArgumentException("Exposure has no coverage.");
    }

    public static String getPrestigeCoverQuoteType(PrestigeVehicleExposureQuote exp) {
        if (exp.prestigeFullCover() != null) return exp.prestigeFullCover().type();
        if (exp.PCTPO() != null) return exp.PCTPO().type();
        if (exp.restorationLaidUp() != null) return exp.restorationLaidUp().type();
        if (exp.roadRaceRally() != null) return exp.roadRaceRally().type();
        if (exp.dedicatedCompetitionCover() != null) return exp.dedicatedCompetitionCover().type();

        throw new IllegalArgumentException("Exposure has no coverage. ");
    }

    public static String getMotorcycleCoverQuoteType(MotorcycleVehicleExposureQuote exp) {
        if (exp.motorFullCover() != null) return exp.motorFullCover().type();
        if (exp.motorTPFT() != null) return exp.motorTPFT().type();
        if (exp.motorTPO() != null) return exp.motorTPO().type();
        if (exp.restorationLaidUp() != null) return exp.restorationLaidUp().type();
        if (exp.motorDedicatedCompetitionCover() != null) return exp.motorDedicatedCompetitionCover().type();
        if (exp.motorcycleOffRoad() != null) return exp.motorcycleOffRoad().type();

        throw new IllegalArgumentException("Exposure has no coverage. ");
    }
}
