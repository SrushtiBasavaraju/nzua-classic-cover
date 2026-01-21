package com.socotra.deployment.customer;

import com.socotra.deployment.ResourceSelectorFactory;
import com.socotra.deployment.TableRecordFetcher;

import java.time.Instant;

public class TableLookUpUtils {
    private final ResourceSelectorFactory resourceSelectorFactory;

    public TableLookUpUtils(ResourceSelectorFactory resourceSelectorFactory) {
        this.resourceSelectorFactory = resourceSelectorFactory;
    }

    public ShortCodeVariables getInsurerShortName() {
        TableRecordFetcher<ExposureInsurerShortCode> environmentVariableTable = resourceSelectorFactory.getSelector(Instant.now())
                .getTable(ExposureInsurerShortCode.class);

        final String CLASSIC_COVER = environmentVariableTable
                .getRecord(ExposureInsurerShortCode.makeKey("ClassicCoverExposureQuote")).orElseThrow().value();

        final String TRAILER = environmentVariableTable
                .getRecord(ExposureInsurerShortCode.makeKey("TrailerExposureQuote")).orElseThrow().value();

        final String PARTS_ACCESSORIES_LOCATION = environmentVariableTable
                .getRecord(ExposureInsurerShortCode.makeKey("PartsAccessoriesLocationExposureQuote")).orElseThrow().value();

        final String ROADSIDE_ASSISTANCE = environmentVariableTable
                .getRecord(ExposureInsurerShortCode.makeKey("RoadsideAssistanceExposureQuote")).orElseThrow().value();

        final String PRESTIGE_COVER = environmentVariableTable
                .getRecord(ExposureInsurerShortCode.makeKey("PrestigeVehicleExposureQuote")).orElseThrow().value();

        final String MOTORCYCLE_COVER = environmentVariableTable
                .getRecord(ExposureInsurerShortCode.makeKey("MotorcycleVehicleExposureQuote")).orElseThrow().value();

        final String MARINE_TRANSIT = environmentVariableTable
                .getRecord(ExposureInsurerShortCode.makeKey("MarineTransitVehicleExposureQuote")).orElseThrow().value();

        return new ShortCodeVariables(CLASSIC_COVER, TRAILER, PARTS_ACCESSORIES_LOCATION, ROADSIDE_ASSISTANCE, PRESTIGE_COVER, MOTORCYCLE_COVER, MARINE_TRANSIT);
    }

    public InsurerVariables getInsurerInformation(String shortCode) {
        TableRecordFetcher<InsurerInformation> environmentVariableTable = resourceSelectorFactory.getSelector(Instant.now())
                .getTable(InsurerInformation.class);

        final String insurerShortCode = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerShortCode();
        final String insurerName = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerName();
        final String insurerTradingName = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerTradingName();
        final String insurerNZBN = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerNZBN();
        final String insurerDateOfIncorporation = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerDateOfIncorporation();
        final String insurerStrengthProvider = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerStrengthProvider();
        final String insurerStrength = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerStrength();
        final String insurerStrengthDescription = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerStrengthDescription();
        final String insurerStrengthRatingDescription = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerStrengthRatingDescription();
        final String insurerAddr1 = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerAddr1();
        final String insurerAddr2 = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerAddr2();
        final String insurerAddrSuburb = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerAddrSuburb();
        final String insurerAddrRegion= environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerAddrRegion();
        final String insurerAddrPostcode = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerAddrPostcode();
        final String insurerContactPersion = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerContactPersion();
        final String insurerContactNum = environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerContactNum();
        final String insurerContactEmail= environmentVariableTable.getRecord(InsurerInformation.makeKey(shortCode)).orElseThrow().insurerContactEmail();

        return new InsurerVariables(
                insurerShortCode,
                insurerName,
                insurerTradingName,
                insurerNZBN,
                insurerDateOfIncorporation,
                insurerStrengthProvider,
                insurerStrength,
                insurerStrengthDescription,
                insurerStrengthRatingDescription,
                insurerAddr1,
                insurerAddr2,
                insurerAddrSuburb,
                insurerAddrRegion,
                insurerAddrPostcode,
                insurerContactPersion,
                insurerContactNum,
                insurerContactEmail
        );
    }
}