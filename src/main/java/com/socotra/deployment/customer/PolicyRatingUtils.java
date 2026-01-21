package com.socotra.deployment.customer;

import com.socotra.coremodel.Charge;
import com.socotra.deployment.DataFetcher;
import com.socotra.deployment.ResourceSelectorFactory;
import com.socotra.platform.tools.ULID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static com.socotra.deployment.customer.RatingUtils.overrideRiskItem;

public class PolicyRatingUtils {
    private static DataFetcher dataFetcher;
    private final ResourceSelectorFactory resourceSelectorFactory;

    public PolicyRatingUtils(DataFetcher dataFetcher, ResourceSelectorFactory resourceSelectorFactory) {
        RatingUtils.dataFetcher = dataFetcher;
        this.resourceSelectorFactory = resourceSelectorFactory;

    }
    private static final Logger logger = LoggerFactory.getLogger(PolicyRatingUtils.class);

    public RatingDTO constructClassicRatingDto(
            ClassicCoverSegment segment,
            RoadsideAssistanceExposurePolicy roadsideAssistance,
            String transactionType,
            ResourceVariables resourceVariables,
            ULID accountLocator,
            List<Charge> pastCharges,
            Instant termStartTime

    ) {
        List<RatingDTO.RiskItem> riskItemDTOs = new ArrayList<>();

        AtomicInteger currentMinAge = new AtomicInteger(100);
        segment.classicVehicleExposures().forEach(exposure -> {
                    ULID exposureStaticLocator = exposure.element().staticLocator();
                    VehicleDetails vehicleDetails = exposure.data().vehicleDetails();

                    BigDecimal expiringUnderwriterPremium = BigDecimal.ZERO;
                    BigDecimal activeRenewalMultiplier = BigDecimal.ONE;

                    if (transactionType.equals(EnumPolicyTransactionType.RENEWAL.getName())) {
                        expiringUnderwriterPremium = getPastExpiringUnderwriterPremium(pastCharges, exposureStaticLocator);
                    } else {
                        activeRenewalMultiplier = getActiveRenewalMultiplier(pastCharges, exposureStaticLocator);
                        logger.info("Updating expiring underwriter premium to " + expiringUnderwriterPremium.toString());
                    }

                    String quoteType = PolicyTypeHelper.getClassicCoverPolicyType(exposure);
                    String vehicleCover = EnumPolicyTypeClassicCover.getCoverByValue(quoteType);
                    riskItemDTOs
                            .add(
                                    constructVehicleRiskItem(
                                            vehicleDetails,
                                            accountLocator,
                                            vehicleCover,
                                            exposure.locator().toString(),
                                            expiringUnderwriterPremium,
                                            activeRenewalMultiplier
                                    )
                            );

                    Integer age = RatingUtils.getPartyAge(accountLocator, exposure.data().vehicleDetails());

                    if (age != null && age < currentMinAge.get()) {
                        currentMinAge.set(age);
                    }
                }
        );

        Integer partyAge = currentMinAge.get();

        List<RatingDTO.Extension> extensionDTOs = addExtensions(
                partyAge,
                segment.trailerExposures(),
                segment.partsAccessoriesLocationExposures(),
                roadsideAssistance,
                pastCharges
        );

        Instant effectiveInstant = segment.originalEffectiveTime();
        OffsetDateTime endTime = segment.endTime().atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime();
        return RatingUtils.constructRatingDTO(
                segment.locator().toString(),
                EnumProductType.CLASSIC.getValue(),
                resourceVariables.RATING_MODEL(),
                resourceVariables.RATING_VERSION(),
                resourceVariables.CURRENCY(),
                EnumProductPolicyWording.CLASSIC.getValue(),
                termStartTime.atZone(ZoneId.of("Pacific/Auckland")).toLocalDate(),
                termStartTime.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime(),
                endTime,
                transactionType,
                extensionDTOs,
                riskItemDTOs
        );
    }

    private static BigDecimal getPastExpiringUnderwriterPremium(List<Charge> pastCharges, ULID exposureStaticLocator) {
        BigDecimal expiringUnderwriterPremium;
        Optional<Charge> expiringUnderwriterPremiumCharge = pastCharges.stream()
                .filter(charge -> charge.chargeType().equals(ChargeType.expiringUnderwriterPremium.toString()))
                .filter(charge -> charge.elementStaticLocator().equals(exposureStaticLocator))
                .toList().stream().findFirst();
        expiringUnderwriterPremium = expiringUnderwriterPremiumCharge
                .map(Charge::amount)
                .orElse(BigDecimal.ZERO);

        logger.info("Updating expiring underwriter premium to " + expiringUnderwriterPremium.toString());
        return expiringUnderwriterPremium;
    }

    public RatingDTO constructPrestigeRatingDto(
            PrestigeCoverSegment segment,
            RoadsideAssistanceExposurePolicy roadsideAssistance,
            String transactionType,
            ResourceVariables resourceVariables,
            ULID accountLocator,
            List<Charge> pastCharges,
            Instant termStartTime
    ) {
        List<RatingDTO.RiskItem> riskItemDTOs = new ArrayList<>();

        AtomicInteger currentMinAge = new AtomicInteger(100);
        segment.prestigeVehicleExposures().forEach(exposure -> {
                    ULID exposureStaticLocator = exposure.element().staticLocator();
                    VehicleDetails vehicleDetails = exposure.data().vehicleDetails();

                    BigDecimal expiringUnderwriterPremium = BigDecimal.ZERO;
                    BigDecimal activeRenewalMultiplier = BigDecimal.ONE;

                    if (transactionType.equals(EnumPolicyTransactionType.RENEWAL.getName())) {
                        expiringUnderwriterPremium = getPastExpiringUnderwriterPremium(pastCharges, exposureStaticLocator);
                    } else {
                        activeRenewalMultiplier = getActiveRenewalMultiplier(pastCharges, exposureStaticLocator);
                        logger.info("Updating active renewal multiplier to " + activeRenewalMultiplier.toString());
                    }

                    String quoteType = PolicyTypeHelper.getPrestigeCoverPolicyType(exposure);
                    String vehicleCover = EnumPolicyTypePrestigeCover.getCoverByValue(quoteType);
                    riskItemDTOs
                            .add(
                                    constructVehicleRiskItem(
                                            vehicleDetails,
                                            accountLocator,
                                            vehicleCover,
                                            exposure.locator().toString(),
                                            expiringUnderwriterPremium,
                                            activeRenewalMultiplier
                                    )
                            );
                    Integer age = RatingUtils.getPartyAge(accountLocator, exposure.data().vehicleDetails());

                    if (age != null && age < currentMinAge.get()) {
                        currentMinAge.set(age);
                    }
                }
        );

        Integer partyAge = currentMinAge.get();

        List<RatingDTO.Extension> extensionDTOs = addExtensions(
                partyAge,
                segment.trailerExposures(),
                segment.partsAccessoriesLocationExposures(),
                roadsideAssistance,
                pastCharges
        );

        Instant startInstant = segment.startTime();
        OffsetDateTime endTime = segment.endTime().atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime();
        return RatingUtils.constructRatingDTO(
                segment.locator().toString(),
                EnumProductType.PRESTIGE.getValue(),
                resourceVariables.RATING_MODEL(),
                resourceVariables.RATING_VERSION(),
                resourceVariables.CURRENCY(),
                EnumProductPolicyWording.PRESTIGE.getValue(),
                termStartTime.atZone(ZoneId.of("Pacific/Auckland")).toLocalDate(),
                termStartTime.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime(),
                endTime,
                transactionType,
                extensionDTOs,
                riskItemDTOs
        );
    }

    public RatingDTO constructMotorcycleRatingDto(
            MotorcycleCoverSegment segment,
            RoadsideAssistanceExposurePolicy roadsideAssistance,
            String transactionType,
            ResourceVariables resourceVariables,
            ULID accountLocator,
            List<Charge> pastCharges,
            Instant termStartTime
    ) {
        List<RatingDTO.RiskItem> riskItemDTOs = new ArrayList<>();

        AtomicInteger currentMinAge = new AtomicInteger(100);
        segment.motorcycleVehicleExposures().forEach(exposure -> {
                    ULID exposureStaticLocator = exposure.element().staticLocator();
                    VehicleDetails vehicleDetails = exposure.data().vehicleDetails();

                    BigDecimal expiringUnderwriterPremium = BigDecimal.ZERO;
                    BigDecimal activeRenewalMultiplier = BigDecimal.ONE;

                    if (transactionType.equals(EnumPolicyTransactionType.RENEWAL.getName())) {
                        expiringUnderwriterPremium = getPastExpiringUnderwriterPremium(pastCharges, exposureStaticLocator);
                    } else {
                        activeRenewalMultiplier = getActiveRenewalMultiplier(pastCharges, exposureStaticLocator);
                        logger.info("Updating expiring underwriter premium to " + expiringUnderwriterPremium.toString());
                    }

                    String quoteType = PolicyTypeHelper.getMotorcycleCoverPolicyType(exposure);
                    String vehicleCover = EnumPolicyTypeMotorcycleCover.getCoverByValue(quoteType);
                    riskItemDTOs
                            .add(
                                    constructVehicleRiskItem(
                                            vehicleDetails,
                                            accountLocator,
                                            vehicleCover,
                                            exposure.locator().toString(),
                                            expiringUnderwriterPremium,
                                            activeRenewalMultiplier
                                    )
                            );
                    Integer age = RatingUtils.getPartyAge(accountLocator, exposure.data().vehicleDetails());

                    if (age != null && age < currentMinAge.get()) {
                        currentMinAge.set(age);
                    }
                }
        );

        Integer partyAge = currentMinAge.get();
        List<RatingDTO.Extension> extensionDTOs = addExtensions(
                partyAge,
                segment.trailerExposures(),
                segment.partsAccessoriesLocationExposures(),
                roadsideAssistance,
                pastCharges
        );

        OffsetDateTime endTime = segment.endTime().atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime();
        return RatingUtils.constructRatingDTO(
                segment.locator().toString(),
                EnumProductType.MOTORCYCLE.getValue(),
                resourceVariables.RATING_MODEL(),
                resourceVariables.RATING_VERSION(),
                resourceVariables.CURRENCY(),
                EnumProductPolicyWording.MOTORCYCLE.getValue(),
                termStartTime.atZone(ZoneId.of("Pacific/Auckland")).toLocalDate(),
                termStartTime.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime(),
                endTime,
                transactionType,
                extensionDTOs,
                riskItemDTOs
        );
    }

    private static RatingDTO.RiskItem constructVehicleRiskItem(
            VehicleDetails details,
            ULID accountLocator,
            String vehicleCover,
            String exposureLocator,
            BigDecimal expiringUnderwriterPremium,
            BigDecimal activeRenewalMultiplier
    ) {
        RatingDTO.Party party = new RatingDTO.Party(
                RatingUtils.getPartyAge(accountLocator, details
                )
        );

        RatingDTO.Vehicle vehicle = new RatingDTO.Vehicle(
                vehicleCover,
                details.vehicleClassification(),
                details.sumInsured(),
                details.vehicleAnnualMileage(),
                party
        );

        UnderwritingDetails underwritingDetails = details.underwritingDetails();

        List<RatingDTO.PremiumDetails> premiumDetails = List.of(new RatingDTO.PremiumDetails(
                        "Expiring Premium",
                        expiringUnderwriterPremium
                )
        );

        RatingDTO.PremiumAdjustments premiumAdjustments = new RatingDTO.PremiumAdjustments(
                underwritingDetails.claimsAdjustment(),
                underwritingDetails.underwriterPremiumAdjustment(),
                underwritingDetails.packageDiscount(),
                underwritingDetails.serviceMarginAdjustment()
        );

        VehicleStorage storage = details.vehicleStorage();
        RatingDTO.Location location = new RatingDTO.Location(
                storage.riskAddressLine1(),
                storage.riskAddressLine2(),
                storage.riskAddressSuburb(),
                storage.riskAddressCity(),
                storage.riskAddressPostcode()
        );

        RatingDTO.RenewalFactors renewalFactors = new RatingDTO.RenewalFactors(
                activeRenewalMultiplier
        );

        RatingDTO.RiskItem riskItem = new RatingDTO.RiskItem(
                exposureLocator,
                vehicle,
                location,
                premiumDetails,
                premiumAdjustments,
                renewalFactors
        );

        boolean isOverride = details.overrideFlag();
        OverrideDetails overrideDetails = details.overrideDetails();
        if (isOverride && overrideDetails != null) overrideRiskItem(riskItem, overrideDetails);

        return riskItem;
    }

    private List<RatingDTO.Extension> addExtensions(
            Integer partyAge,
            Collection<TrailerExposurePolicy> trailerExposures,
            Collection<PartsAccessoriesLocationExposurePolicy> partsAccessoriesLocationExposures,
            RoadsideAssistanceExposurePolicy roadsideAssistance,
            List<Charge> pastCharges
    ) {
        List<RatingDTO.Extension> extensions = new ArrayList<>();

        if (roadsideAssistance != null) {
            extensions.add(
                    constructRoadsideAssistanceExtension(roadsideAssistance)
            );
        }

        if (!trailerExposures.isEmpty()) {
            extensions.add(
                    constructTrailerExtensions(partyAge, trailerExposures, pastCharges)
            );
        }

        if (!partsAccessoriesLocationExposures.isEmpty()) {
            extensions.add(
                    constructLocationExtensions(
                            partyAge,
                            partsAccessoriesLocationExposures,
                            pastCharges
                    )
            );
        }
        return extensions;
    }

    private RatingDTO.Extension constructTrailerExtensions(
            Integer partyAge,
            Collection<TrailerExposurePolicy> exposures,
            List<Charge> pastCharges
    ) {
        String vehicleCover = EnumPolicyTypeClassicCover.OPTIONAL_TRAILER_EXTENSION.getCover();

        RatingDTO.Party party = new RatingDTO.Party(partyAge);

        List<RatingDTO.TrailerRiskItem> riskItems =  exposures.stream().map(exposure -> {
                    String ratingCode = "TRL";
                    TrailerExposurePolicy.TrailerExposurePolicyData data = exposure.data();
                    UnderwritingDetails underwritingDetails = data.underwritingDetails();
                    BigDecimal sumInsured = data.trailerSumInsured();

                    RatingDTO.Vehicle vehicle = new RatingDTO.Vehicle(
                            vehicleCover,
                            ratingCode,
                            sumInsured,
                            "None",
                            party
                    );

                    BigDecimal activeRenewalMultiplier = getActiveRenewalMultiplier(
                            pastCharges, exposure.element().staticLocator()
                    );
                    logger.info("Updating active renewal multiplier to " + activeRenewalMultiplier.toString());

                    RatingDTO.RenewalFactors renewalFactors = new RatingDTO.RenewalFactors(
                            activeRenewalMultiplier
                    );

                    ULID exposureStaticLocator = exposure.element().staticLocator();
                    BigDecimal expiringUnderwriterPremium = getPastExpiringUnderwriterPremium(pastCharges, exposureStaticLocator);
                    logger.info("Updating expiring underwriter premium to " + expiringUnderwriterPremium.toString());

                    List<RatingDTO.PremiumDetails> premiumDetails = List.of(new RatingDTO.PremiumDetails(
                                    "Expiring Premium",
                                    expiringUnderwriterPremium
                            )
                    );

                    RatingDTO.PremiumAdjustments premiumAdjustments = new RatingDTO.PremiumAdjustments(
                            underwritingDetails.claimsAdjustment(),
                            underwritingDetails.underwriterPremiumAdjustment(),
                            underwritingDetails.claimsAdjustment(),
                            underwritingDetails.serviceMarginAdjustment()
                    );

                    Address address = data.trailerLocation();
                    RatingDTO.Location location = new RatingDTO.Location(
                            address.addressLine1(),
                            address.addressLine2(),
                            address.suburb(),
                            address.city(),
                            address.postcode()
                    );

                    RatingDTO.TrailerRiskItem riskItem = new RatingDTO.TrailerRiskItem(
                            exposure.locator().toString(),
                            vehicle,
                            location,
                            premiumDetails,
                            premiumAdjustments,
                            renewalFactors
                    );

                    boolean isOverride = data.overrideFlag();
                    OverrideDetails overrideDetails = data.overrideDetails();
                    if (isOverride && overrideDetails != null) overrideRiskItem(riskItem, overrideDetails);


                    return riskItem;
                }
        ).toList();
        return new RatingDTO.TrailerExtension(riskItems);
    }

    private RatingDTO.SparePartsAccessoriesExtension constructLocationExtensions(Integer partyAge, Collection<PartsAccessoriesLocationExposurePolicy> exposures, List<Charge> pastCharges) {
        String vehicleCover = EnumPolicyTypeClassicCover.OPTIONAL_SPARE_PARTS_EXTENSION.getCover();

        RatingDTO.Party party = new RatingDTO.Party(partyAge);

        List<RatingDTO.SparePartsAccessoriesRiskItem> riskItems = exposures.stream().map(exposure -> {
                    String ratingCode = "SPA & ACC";
                    PartsAccessoriesLocationExposurePolicy.PartsAccessoriesLocationExposurePolicyData data = exposure.data();
                    UnderwritingDetails underwritingDetails = data.underwritingDetails();
                    BigDecimal sumInsured = data.totalSumInsured();

                    RatingDTO.SparePartsAccessoriesRiskItem.SparePartsAndAccessories sparePartsAndAccessories= new RatingDTO.SparePartsAccessoriesRiskItem.SparePartsAndAccessories(
                            vehicleCover,
                            ratingCode,
                            sumInsured,
                            party
                    );

                    BigDecimal activeRenewalMultiplier = getActiveRenewalMultiplier(
                            pastCharges, exposure.element().staticLocator()
                    );
                    logger.info("Updating active renewal multiplier to " + activeRenewalMultiplier.toString());

                    RatingDTO.RenewalFactors renewalFactors = new RatingDTO.RenewalFactors(
                            activeRenewalMultiplier
                    );

                    ULID exposureStaticLocator = exposure.element().staticLocator();
                    BigDecimal expiringUnderwriterPremium = getPastExpiringUnderwriterPremium(pastCharges, exposureStaticLocator);
                    logger.info("Updating expiring underwriter premium to " + expiringUnderwriterPremium.toString());

                    List<RatingDTO.PremiumDetails> premiumDetails = List.of(new RatingDTO.PremiumDetails(
                                    "Expiring Premium",
                                    expiringUnderwriterPremium
                            )
                    );

                    RatingDTO.PremiumAdjustments premiumAdjustments = new RatingDTO.PremiumAdjustments(
                            underwritingDetails.claimsAdjustment(),
                            underwritingDetails.underwriterPremiumAdjustment(),
                            underwritingDetails.claimsAdjustment(),
                            underwritingDetails.serviceMarginAdjustment()
                    );

                    Address address = data.address();
                    RatingDTO.Location location = new RatingDTO.Location(
                            address.addressLine1(),
                            address.addressLine2(),
                            address.suburb(),
                            address.city(),
                            address.postcode()
                    );

                    RatingDTO.SparePartsAccessoriesRiskItem riskItem = new RatingDTO.SparePartsAccessoriesRiskItem(
                            exposure.locator().toString(),
                            sparePartsAndAccessories,
                            location,
                            premiumDetails,
                            premiumAdjustments,
                            renewalFactors
                    );

                    boolean isOverride = data.overrideFlag();
                    OverrideDetails overrideDetails = data.overrideDetails();
                    if (isOverride && overrideDetails != null) overrideRiskItem(riskItem, overrideDetails);

                    return riskItem;
                }
        ).toList();

        return new RatingDTO.SparePartsAccessoriesExtension(riskItems);
    }

    private static RatingDTO.RoadsideAssistanceExtension constructRoadsideAssistanceExtension(
            RoadsideAssistanceExposurePolicy roadsideAssistance
    ) {
        RatingDTO.RoadsideAssistanceExtension roadsideAssistanceExtension = new RatingDTO.RoadsideAssistanceExtension();

        RoadsideAssistanceExposurePolicy.RoadsideAssistanceExposurePolicyData roadsideAssistanceData = roadsideAssistance.data();
        OverrideDetails roadsideAssistanceOverrideDetails = roadsideAssistanceData.overrideDetails();
        if (roadsideAssistanceData.overrideFlag() && roadsideAssistanceOverrideDetails != null) {
            roadsideAssistanceExtension.setOverrideDetails(
                    new RatingDTO.OverrideDTO(
                            roadsideAssistanceOverrideDetails.fACompanyPremium(),
                            roadsideAssistanceOverrideDetails.fAFENZLevy(),
                            roadsideAssistanceOverrideDetails.fAInvoiceGST(),
                            roadsideAssistanceOverrideDetails.fAInvoicePremium(),
                            roadsideAssistanceOverrideDetails.fAServiceMargin(),
                            roadsideAssistanceOverrideDetails.fAUnderwriterPremium()
                    )
            );
        }
        return roadsideAssistanceExtension;
    }

    private static BigDecimal getActiveRenewalMultiplier(List<Charge> pastCharges, ULID exposureStaticLocator) {
        Optional<Charge> activeRenewalMultiplierCharge = pastCharges.stream()
                .filter(charge -> charge.chargeType().equals(ChargeType.activeRenewalMultiplier.toString()))
                .filter(charge -> charge.elementStaticLocator().equals(exposureStaticLocator))
                .toList().stream().findFirst();

        return activeRenewalMultiplierCharge
                .map(Charge::amount)
                .orElse(BigDecimal.ONE);
    }
}
