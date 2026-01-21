package com.socotra.deployment.customer.classiccover;
import com.socotra.deployment.customer.*;

import com.socotra.coremodel.Element;
import com.socotra.coremodel.UnderwritingFlagCore;
import com.socotra.coremodel.UnderwritingModification;
import com.socotra.deployment.customer.*;
import com.socotra.coremodel.UnderwritingLevel;
import com.socotra.platform.tools.ULID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.socotra.deployment.DataFetcherFactory;
import com.socotra.coremodel.TransactionPricing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ClassicUnderwritingPluginImpl implements UnderwritingPlugin {
    private static final Logger logger = LoggerFactory.getLogger(ClassicUnderwritingPluginImpl.class);

    @Override
    public UnderwritingModification underwrite(ClassicCoverQuoteRequest classicCoverQuoteRequest) {
        logger.debug("ClassicCoverRequest underwriting input request: {}", classicCoverQuoteRequest.toString());
        List<UnderwritingFlagCore> flags = addFlags(classicCoverQuoteRequest);

        return UnderwritingModification.builder()
                .flagsToCreate(flags)
                .build();
    }

    @Override
    public UnderwritingModification underwrite(ClassicCoverRequest request) {
        logger.debug("ClassicCoverRequest underwriting input request: {}", request.toString());
        List<UnderwritingFlagCore> flags = addFlags(request);

        return UnderwritingModification.builder()
                .flagsToCreate(flags)
                .build();
    }


    private List<UnderwritingFlagCore> addFlags(ClassicCoverQuoteRequest request){
        List<UnderwritingFlagCore> flags = new ArrayList<>();
        var quote = request.quote();
        BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(quote.element().elements());
        List<Element> elements = DataExtractionUtils.extractVehicleExposureElements(quote.element().elements());

        quote.classicVehicleExposures().forEach(vehicleExposure -> {
            VehicleDetails details = vehicleExposure.data().vehicleDetails();
            List<NamedDriverDetails> drivers = vehicleExposure.data().vehicleDetails().namedDriverDetails();
            BigDecimal vehicleSumInsured = vehicleExposure.data().vehicleDetails().sumInsured();
            Element element = vehicleExposure.element();
            if (details != null) {
                var conditions = createConditions(details, drivers, totalSumInsured, vehicleSumInsured,quote, element, elements);

                addLearnersFlags(flags, conditions, quote.locator());
                addRestrictedFlags(flags, conditions, quote.locator(), drivers, quote.data().policyDisclosureDetails());
                addFullFlags(flags, conditions, quote.locator());
                addExpertFlags(flags, conditions, quote.locator(), totalSumInsured, vehicleSumInsured, quote.data().policyDisclosureDetails());
            }
        });

        return flags;
    }

    private List<UnderwritingFlagCore> addFlags(ClassicCoverRequest request){
        List<UnderwritingFlagCore> flags = new ArrayList<>();
        var policy = request.segment();

        ULID transactionLocator = request.segment().get().transactionLocator();

        policy.map( data ->{
            BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(data.element().elements());
            List<Element> elements = DataExtractionUtils.extractVehicleExposureElements(data.element().elements());

            data.classicVehicleExposures().forEach(vehicleExposure -> {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();
                List<NamedDriverDetails> drivers = vehicleExposure.data().vehicleDetails().namedDriverDetails();
                BigDecimal vehicleSumInsured = vehicleExposure.data().vehicleDetails().sumInsured();

                Element element = vehicleExposure.element();
                if (details != null) {
                    var conditions = createConditions(details, drivers, totalSumInsured, vehicleSumInsured, data, element, elements);


                    addLearnersFlags(flags, conditions, data.locator());
                    addRestrictedFlags(flags, conditions, data.locator(), drivers, data.data().policyDisclosureDetails());
                    addFullFlags(flags, conditions, data.locator());
                    addExpertFlags(flags, conditions, data.locator(), totalSumInsured, vehicleSumInsured, data.data().policyDisclosureDetails());
                    addManualReviewFlags(flags, data, totalSumInsured, elements, data.locator(), transactionLocator);
                }
            });

            return flags;
        });

        return flags;

    }


    private void addManualReviewFlags(List<UnderwritingFlagCore> flags, ClassicCoverSegment segment, BigDecimal totalSumInsured, List<Element> elements, ULID locator, ULID transactionLocator) {

        TransactionPricing pricing = DataFetcherFactory.get().getTransactionPricing(transactionLocator);

        logger.info("LOCATOR: {}, TRANSACTION LOCATOR: {}", locator, transactionLocator);


        List<ManualReviewUtils.ConditionResult> manualReviewResults =
                ManualReviewUtils.evaluateManualReviewForClassicSegment(segment, totalSumInsured, elements, pricing);

        List<String> triggeredNotes = manualReviewResults.stream()
                .filter(ManualReviewUtils.ConditionResult::isTriggered)
                .map(ManualReviewUtils.ConditionResult::getNote)
                .filter(note -> note != null && !note.isBlank())
                .toList();

        if (!triggeredNotes.isEmpty()) {
            String combinedNote = "Manual Review Required: " + String.join(", ", triggeredNotes);

            logger.warn(combinedNote);

            flags.add(UnderwritingFlagCore.builder()
                    .note(combinedNote)
                    .level(UnderwritingLevel.info)
                    .elementLocator(locator)
                    .build());
        }
    }


    private record ConditionSet(
            UnderwritingRulesUtils.VehicleKartTypeCondition vehicleKartType,
            UnderwritingRulesUtils.VehicleOtherTypeCondition vehicleOtherType,
            UnderwritingRulesUtils.VehicleClassificationCondition vehicleClass,
            UnderwritingRulesUtils.VehicleDriveWayStorageCondition vehicleDriveWayStorage,
            UnderwritingRulesUtils.VehicleStreetStorageCondition vehicleStreetStorage,
            UnderwritingRulesUtils.VehicleOtherStorageCondition vehicleOtherStorage,
            UnderwritingRulesUtils.BusinessUseCartageCondition businessUseCartageCondition,
            UnderwritingRulesUtils.BusinessUseOtherCondition businessUseOtherCondition,
            UnderwritingRulesUtils.VehicleModificationCondition vehicleMod,
            UnderwritingRulesUtils.VehicleStolenCondition stolen,
            UnderwritingRulesUtils.DriverDetailCondition driverDetail,
            UnderwritingRulesUtils.NamedDriverUnderTwentyFive namedDriverUnderTwentyFive,
            UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition driverLicenseAndYearConditionDetail,
            UnderwritingRulesUtils.NamedDriverLicenceNotFull namedDriverLicenceNotFull,
            UnderwritingRulesUtils.SumInsuredCondition sumInsured,
            UnderwritingRulesUtils.TotalSumInsuredCondition totalSumInsured,
            UnderwritingRulesUtils.LicenceDisclosureCondition licence,
            UnderwritingRulesUtils.LicenseLossMoreThanTwelve licenseLossMoreThanTwelve,
            UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition convictionOverSeven,
            UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition convictionWithinSeven,
            UnderwritingRulesUtils.AccidentsDisclosureCondition accidents,
            UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition accidentsTwoOrMore,
            UnderwritingRulesUtils.PriorClaimWithLastTweleve priorClaimWithLastTweleve,
            UnderwritingRulesUtils.TargaCondition targa,
            UnderwritingRulesUtils.TrackCondition track,
            UnderwritingRulesUtils.GTMembershipCondition gtMembership,
            UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition cancelled,
            UnderwritingRulesUtils.PendingProsecutionCondition prosecution,
            UnderwritingRulesUtils.BankruptcyCondition bankruptcy,
            UnderwritingRulesUtils.ClaimDeclinedCondition claimDeclined
    ) {}

    private ConditionSet createConditions(VehicleDetails details, List<NamedDriverDetails> driverDetails, BigDecimal totalSumInsured, BigDecimal vehicleSumInsured, ClassicCoverQuote quote, Element element, List<Element> elements){
        return new ConditionSet(
                new UnderwritingRulesUtils.VehicleKartTypeCondition(details),
                new UnderwritingRulesUtils.VehicleOtherTypeCondition(details),
                new UnderwritingRulesUtils.VehicleClassificationCondition(details),
                new UnderwritingRulesUtils.VehicleDriveWayStorageCondition(details),
                new UnderwritingRulesUtils.VehicleStreetStorageCondition(details),
                new UnderwritingRulesUtils.VehicleOtherStorageCondition(details),
                new UnderwritingRulesUtils.BusinessUseCartageCondition(details),
                new UnderwritingRulesUtils.BusinessUseOtherCondition(details),
                new UnderwritingRulesUtils.VehicleModificationCondition(details),
                new UnderwritingRulesUtils.VehicleStolenCondition(details),
                new UnderwritingRulesUtils.DriverDetailCondition(driverDetails),
                new UnderwritingRulesUtils.NamedDriverUnderTwentyFive(driverDetails),
                new UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition(driverDetails),
                new UnderwritingRulesUtils.NamedDriverLicenceNotFull(driverDetails),
                new UnderwritingRulesUtils.SumInsuredCondition(vehicleSumInsured, UnderwritingRulesUtils.ProductType.CLASSIC),
                new UnderwritingRulesUtils.TotalSumInsuredCondition(totalSumInsured, elements),
                new UnderwritingRulesUtils.LicenceDisclosureCondition(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.LicenseLossMoreThanTwelve(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.AccidentsDisclosureCondition(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.PriorClaimWithLastTweleve(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.TargaCondition(element.elements()),
                new UnderwritingRulesUtils.TrackCondition(element.elements()),
                new UnderwritingRulesUtils.GTMembershipCondition(quote.GTClubMembershipExposure()),
                new UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.PendingProsecutionCondition(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.BankruptcyCondition(quote.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.ClaimDeclinedCondition(quote.data().policyDisclosureDetails())
        );
    }

    private ConditionSet createConditions(VehicleDetails details, List<NamedDriverDetails> driverDetails, BigDecimal totalSumInsured, BigDecimal vehicleSumInsured, ClassicCoverSegment segment, Element element,  List<Element> elements){
        return new ConditionSet(
                new UnderwritingRulesUtils.VehicleKartTypeCondition(details),
                new UnderwritingRulesUtils.VehicleOtherTypeCondition(details),
                new UnderwritingRulesUtils.VehicleClassificationCondition(details),
                new UnderwritingRulesUtils.VehicleDriveWayStorageCondition(details),
                new UnderwritingRulesUtils.VehicleStreetStorageCondition(details),
                new UnderwritingRulesUtils.VehicleOtherStorageCondition(details),
                new UnderwritingRulesUtils.BusinessUseCartageCondition(details),
                new UnderwritingRulesUtils.BusinessUseOtherCondition(details),
                new UnderwritingRulesUtils.VehicleModificationCondition(details),
                new UnderwritingRulesUtils.VehicleStolenCondition(details),
                new UnderwritingRulesUtils.DriverDetailCondition(driverDetails),
                new UnderwritingRulesUtils.NamedDriverUnderTwentyFive(driverDetails),
                new UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition(driverDetails),
                new UnderwritingRulesUtils.NamedDriverLicenceNotFull(driverDetails),
                new UnderwritingRulesUtils.SumInsuredCondition(vehicleSumInsured, UnderwritingRulesUtils.ProductType.CLASSIC),
                new UnderwritingRulesUtils.TotalSumInsuredCondition(totalSumInsured, elements),
                new UnderwritingRulesUtils.LicenceDisclosureCondition(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.LicenseLossMoreThanTwelve(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.AccidentsDisclosureCondition(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.PriorClaimWithLastTweleve(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.TargaCondition(element.elements()),
                new UnderwritingRulesUtils.TrackCondition(element.elements()),
                new UnderwritingRulesUtils.GTMembershipCondition(segment.GTClubMembershipExposure()),
                new UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.PendingProsecutionCondition(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.BankruptcyCondition(segment.data().policyDisclosureDetails()),
                new UnderwritingRulesUtils.ClaimDeclinedCondition(segment.data().policyDisclosureDetails())
        );
    }

    private void addLearnersFlags(List<UnderwritingFlagCore> flags, ConditionSet conditions, ULID locator){
        checkAndAddFlag(flags, conditions.accidents.getAuthorityLevel(), 1, locator,
                "Level 1 - Single claim cost less than $11,500");
        checkAndAddFlag(flags, conditions.sumInsured.getAuthorityLevel(), 1, locator,
                "Level 1 - Classic Vehicle Sum Insured under $50,000");
    }

    private void addRestrictedFlags(List<UnderwritingFlagCore> flags, ConditionSet conditions, ULID locator, List<NamedDriverDetails> drivers, PolicyDisclosureDetails details){
        checkAndAddFlag(flags, conditions.vehicleKartType.getAuthorityLevel(), 2, locator,
                "Level 2 - Vehicle Type is Kart");
        checkAndAddFlag(flags, conditions.vehicleOtherType.getAuthorityLevel(), 2, locator,
                "Level 2 - Vehicle Type is Other");
        checkAndAddFlag(flags, conditions.vehicleClass.getAuthorityLevel(), 2, locator,
                "Level 2 - Vehicle Classification Accommodation Vehicle (ACO)");
        checkAndAddFlag(flags, conditions.vehicleMod.getAuthorityLevel(), 2, locator,
                "Level 2 - Vehicle Modifications Other noted");
        checkAndAddFlag(flags, conditions.vehicleDriveWayStorage.getAuthorityLevel(), 2, locator,
                "Level 2 - Vehicle Storage is Driveway / Carport");
        checkAndAddFlag(flags, conditions.driverDetail.getAuthorityLevel(), 2, locator,
                "Level 2 - Licence year issued is greater than 2 years ago");
        checkAndAddFlag(flags, conditions.driverLicenseAndYearConditionDetail.getAuthorityLevel(), 2, locator,
                "Level 2 - Full driver’s licence issued less than 2 years ago");
        checkAndAddFlag(flags, conditions.namedDriverUnderTwentyFive.getAuthorityLevel(), 2, locator,
                "Level 2 - Under 25 Named Driver (not as main driver)");
        checkAndAddFlag(flags, conditions.namedDriverLicenceNotFull.getAuthorityLevel(), 2, locator,
                namedDriverLicenceTypeMessage(drivers));
        checkAndAddFlag(flags, conditions.sumInsured.getAuthorityLevel(), 2, locator,
                "Level 2 - Classic Vehicle Sum Insured $50,001 - $150,000");
        checkAndAddFlag(flags, conditions.accidents.getAuthorityLevel(), 2, locator,
                "Level 2 - Single claim cost between $11,500 and $28,750)");

    }

    private void addFullFlags(List<UnderwritingFlagCore> flags, ConditionSet conditions, ULID locator){
        checkAndAddFlag(flags, conditions.sumInsured.getAuthorityLevel(), 3, locator,
                "Level 3 - Classic Vehicle Sum Insured $150,001 - $350,000");
        checkAndAddFlag(flags, conditions.businessUseCartageCondition.getAuthorityLevel(), 3, locator,
                "Level 3 - Business Use is Cartage of Business Stock / Tools of Trade");
        checkAndAddFlag(flags, conditions.businessUseOtherCondition.getAuthorityLevel(), 3, locator,
                "Level 3 - Business Use is Other");
        checkAndAddFlag(flags, conditions.licence.getAuthorityLevel(), 3, locator,
                "Level 3 - Loss of Licence between 5 and 7 years ago");
        checkAndAddFlag(flags, conditions.convictionOverSeven.getAuthorityLevel(), 3, locator,
                "Level 3 - Criminal Conviction over 7 years ago");
        checkAndAddFlag(flags, conditions.stolen.getAuthorityLevel(), 3, locator,
                "Level 3 - Vehicle Reported Stolen in vehicle lookup service");
        checkAndAddFlag(flags, conditions.totalSumInsured.getAuthorityLevel(), 3, locator,
                "Level 3 - Total Fleet Sum Insured $2,000,001 - $3,000,000, check total location accumulation");
    }

    private void addExpertFlags(List<UnderwritingFlagCore> flags, ConditionSet conditions, ULID locator, BigDecimal totalSumInsured, BigDecimal vehicleSumInsured,  PolicyDisclosureDetails details){
        BigDecimal limit = new BigDecimal("575000");
        BigDecimal limitTotalSumInsured = new BigDecimal("5750000");
        String suspensionPeriod = getLossOfLicensePeriod(details);

        checkAndAddFlag(flags, conditions.targa.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Targa Tour Extension selected, this requires Targa Tour Application to be submitted");
        checkAndAddFlag(flags, conditions.track.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Track Day Extension selected, this requires Track Day Application to be submitted");
        checkAndAddFlag(flags, conditions.gtMembership.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - GT Membership Track Day Extension selected, this requires Track Day Application to be submitted");
        checkAndAddFlag(flags, conditions.licence.getAuthorityLevel(), 4, locator, "Refer to Insurer - Loss of Licence within the last 5 years");
        checkAndAddFlag(flags, conditions.licenseLossMoreThanTwelve.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Loss of Licence suspension period is " + suspensionPeriod);
        checkAndAddFlag(flags, conditions.licence.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Loss of Licence with the last 5 years");
        checkAndAddFlag(flags, conditions.convictionWithinSeven.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Criminal conviction within the past 7 years");
        checkAndAddFlag(flags, conditions.cancelled.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Insurance has previously been cancelled/declined");
        checkAndAddFlag(flags, conditions.prosecution.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Policy holder/driver has a prosecution pending");
        checkAndAddFlag(flags, conditions.bankruptcy.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Policy holder/driver has a been declared bankrupt");
        checkAndAddFlag(flags, conditions.claimDeclined.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - prior claim declined");
        checkAndAddFlag(flags, conditions.accidentsTwoOrMore.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - two or more claims (excluding Window/Glass) in past 12 months");
        checkAndAddFlag(flags, conditions.driverDetail.getAuthorityLevel(), 4, locator,
                "Refer to Insurer - Main driver is under 25");
        checkAndAddFlag(flags, conditions.vehicleStreetStorage.getAuthorityLevel(), 4, locator,
                "Level 4 - Vehicle Storage is Street'");
        checkAndAddFlag(flags, conditions.vehicleOtherStorage.getAuthorityLevel(), 4, locator,
                "Level 4 - Vehicle Storage is Other'");

        if(totalSumInsured.compareTo(limitTotalSumInsured) <= 0) {
            checkAndAddFlag(flags, conditions.totalSumInsured.getAuthorityLevel(), 4, locator,
                    "Level 4 Total Fleet Sum Insured $3,000,001 - $5,750,000, check total location accumulation");
        }else {
            checkAndAddFlag(flags, conditions.totalSumInsured.getAuthorityLevel(), 4, locator,
                    "Refer to Insurer - Total Fleet Sum Insured over $5,750,000, check total location accumulation");
        }

        if(vehicleSumInsured.compareTo(limit) <= 0){
            checkAndAddFlag(flags, conditions.sumInsured.getAuthorityLevel(), 4, locator,
                    "Level 4 - Classic Vehicle Sum Insured $350,001 - $575,000");
        }else{
            checkAndAddFlag(flags, conditions.sumInsured.getAuthorityLevel(), 4, locator,
                    "Refer to Insurer - Classic Vehicle Sum Insured over $575,000");
        }
        if (details != null && details.claimsDisclosureDetails() != null) {
            for (PolicyClaimsDisclosureDetails claimDetails : details.claimsDisclosureDetails()) {
                String costDisclosureMessage = getCostDisclosureMessage(claimDetails);
                if (claimDetails.policyDisclosureClaimCost() != null) {
                    for (String cost : claimDetails.policyDisclosureClaimCost()) {
                        if ("$28,750 - $57,500".equalsIgnoreCase(cost) || "Over $57,500".equalsIgnoreCase(cost)) {
                            checkAndAddFlag(flags, conditions.priorClaimWithLastTweleve.getAuthorityLevel(), 4, locator, costDisclosureMessage);
                        }
                    }
                }
            }
        }
    }

    private static String getLossOfLicensePeriod(PolicyDisclosureDetails details) {
        String suspensionPeriod = "";
        if (details == null ||
                details.policyLostLicenceDisclosureDetails() == null ||
                details.policyLostLicenceDisclosureDetails().isEmpty()) {
            return suspensionPeriod;
        }


        for (LicenceLostDisclosureDetails licenseDetails : details.policyLostLicenceDisclosureDetails()) {
            if (licenseDetails == null ||
                    licenseDetails.policyDisclosureLostLicenceSuspensionPeriod() == null) {
                continue;
            }

            for (String lossPeriod : licenseDetails.policyDisclosureLostLicenceSuspensionPeriod()) {
                if (lossPeriod == null) continue;

                if ("12 Months".equalsIgnoreCase(lossPeriod) || "Indefinite".equalsIgnoreCase(lossPeriod)) {
                    suspensionPeriod = lossPeriod;
                    break;
                } else if ("Other - Please specify".equalsIgnoreCase(lossPeriod)) {
                    String other = licenseDetails.policyDisclosureLostLicenceSuspensionPeriodOther();
                    if (other != null && !other.isEmpty()) {
                        suspensionPeriod = other;
                    }
                }
            }
        }

        return suspensionPeriod;
    }

    private static String getCostDisclosureMessage(PolicyClaimsDisclosureDetails claimDetails) {
        String costMessage = "";
        if (claimDetails == null ||
                claimDetails.policyDisclosureClaimCost() == null ||
                claimDetails.policyDisclosureClaimCost().isEmpty()) {
            return costMessage;
        }
        String costOver57 = claimDetails.policyDisclosureClaimCostOver50k().toString();
        for (String cost : claimDetails.policyDisclosureClaimCost()){
            if("Over $57,500".equalsIgnoreCase(cost)){
                costMessage = "Refer to Insurer - large loss single claim within last 12 months " + cost + ": $" + costOver57;
            }else{
                costMessage = "Refer to Insurer - large loss single claim within last 12 months " + cost;
            }
        }
        return costMessage;
    }

    private String namedDriverLicenceTypeMessage(List<NamedDriverDetails> drivers){
        String message = "";

        if (drivers == null || drivers.isEmpty()) {
            return message;
        }

        for (NamedDriverDetails driver : drivers) {
            if (driver == null) {
                continue;
            }

            List<String> licenceTypes = driver.vehicleDriverLicenceType();
            if (licenceTypes == null) {
                continue;
            }

            for (String licence : licenceTypes) {
                if (!"Full".equalsIgnoreCase(licence)) {
                    message = "Level 2 - Driver’s Licence is " + licence;
                }
            }
        }

        return message;
    }



    private void checkAndAddFlag(List<UnderwritingFlagCore> flags, int getLevel, int targetLevel, ULID locator, String message){
        if(getLevel == targetLevel){
            flags.add(UnderwritingFlagCore.builder()
                    .note(message)
                    .level(UnderwritingLevel.info)
                    .elementLocator(locator)
                    .build());
        }
    }
}
