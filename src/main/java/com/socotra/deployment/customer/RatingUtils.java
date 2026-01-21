package com.socotra.deployment.customer;

import com.socotra.coremodel.ChargeHandling;
import com.socotra.coremodel.Element;
import com.socotra.coremodel.RatingItem;
import com.socotra.coremodel.TransactionPricing;
import com.socotra.deployment.DataFetcher;
import com.socotra.deployment.ResourceSelector;
import com.socotra.deployment.TableRecordFetcher;
import com.socotra.platform.tools.ULID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class RatingUtils {
    public static DataFetcher dataFetcher;
    private final ResourceSelector resourceSelector;


    public RatingUtils(DataFetcher dataFetcher, ResourceSelector resourceSelector) {
        RatingUtils.dataFetcher = dataFetcher;
        this.resourceSelector = resourceSelector;

    }

    private static final Logger logger = LoggerFactory.getLogger(RatingUtils.class);

    public static RatingDTO constructRatingDTO(
            String quoteLocator,
            String productType,
            String ratingModel,
            String ratingVersion,
            String currency,
            String policyWording,
            LocalDate effectiveDate,
            OffsetDateTime startDate,
            OffsetDateTime endDate,
            String transactionType,
            List<RatingDTO.Extension> extensions,
            List<RatingDTO.RiskItem> riskItems
    ) {


        RatingDTO.Policy policy = new RatingDTO.Policy(
                quoteLocator,
                productType,
                ratingModel,
                ratingVersion,
                effectiveDate,
                startDate,
                endDate,
                transactionType,
                currency,
                policyWording,
                extensions,
                riskItems
        );

        return new RatingDTO(policy);
    }

    public static Integer getPartyAge(ULID accountLocator, VehicleDetails details) {
        Integer driverAge;
        List<Integer> ages = List.of();
        // Get all drivers, sort by age, and find youngest
        if (details.namedDriverDetails() != null) {
            ages = details.namedDriverDetails().stream()
                    .filter(Objects::nonNull)
                    .filter(NamedDriverDetails::vehicleDriverMainFlag)
                    .map(NamedDriverDetails::vehicleDriverAge)
                    .sorted()
                    .toList();
        }

        if (!ages.isEmpty()) {
            driverAge = ages.get(0); // Get the youngest driver's age
        } else {
            driverAge = getPolicyHolderAge(accountLocator);
        }
        return driverAge;
    }

    public static Integer getPolicyHolderAge(ULID accountLocator) {
        Object account = dataFetcher.getAccount(accountLocator);
        if (account instanceof PersonAccount personAccount) {
            return Period.between(personAccount.data().personDOB(), LocalDate.now()).getYears();
        } else if (account instanceof OrganisationAccount organisationAccount) {
            throw new IllegalArgumentException("No handling yet for organisation account driver age");
        }
        throw new IllegalArgumentException("No account found with locator: " + accountLocator);
    }

    private static RatingDTO.RiskItem constructVehicleRiskItem(VehicleDetails details, ULID accountLocator, String vehicleCover, String exposureLocator) {
        RatingDTO.Party party = new RatingDTO.Party(
                getPartyAge(accountLocator, details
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
                        BigDecimal.ZERO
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
                underwritingDetails.activeRenewalMultiplier()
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


    private static RatingDTO.Extension constructTrailerExtensions(Integer partyAge, Collection<TrailerExposureQuote> exposures) {
        String vehicleCover = EnumQuoteTypeClassicCover.OPTIONAL_TRAILER_EXTENSION.getCover();

        RatingDTO.Party party = new RatingDTO.Party(
                partyAge
        );

        List<RatingDTO.TrailerRiskItem> riskItems =  exposures.stream().map(exposure -> {
                    String ratingCode = "TRL";
                    TrailerExposureQuote.TrailerExposureQuoteData data = exposure.data();
                    UnderwritingDetails underwritingDetails = data.underwritingDetails();
                    BigDecimal sumInsured = data.trailerSumInsured();

                    RatingDTO.Vehicle vehicle = new RatingDTO.Vehicle(
                            vehicleCover,
                            ratingCode,
                            sumInsured,
                            "None",
                            party
                    );

                    List<RatingDTO.PremiumDetails> premiumDetails = List.of(new RatingDTO.PremiumDetails(
                                    "Expiring Premium",
                                    BigDecimal.ZERO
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

                    RatingDTO.RenewalFactors renewalFactors = new RatingDTO.RenewalFactors(
                            underwritingDetails.activeRenewalMultiplier()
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

    private static RatingDTO.SparePartsAccessoriesExtension constructLocationExtensions(Integer partyAge, Collection<PartsAccessoriesLocationExposureQuote> exposures) {
        String vehicleCover = EnumQuoteTypeClassicCover.OPTIONAL_SPARE_PARTS_EXTENSION.getCover();

        RatingDTO.Party party = new RatingDTO.Party(
                partyAge
        );

        List<RatingDTO.SparePartsAccessoriesRiskItem> riskItems = exposures.stream().map(exposure -> {
                    String ratingCode = "SPA & ACC";
                    PartsAccessoriesLocationExposureQuote.PartsAccessoriesLocationExposureQuoteData data = exposure.data();
                    UnderwritingDetails underwritingDetails = data.underwritingDetails();
                    BigDecimal sumInsured = data.totalSumInsured();

                    RatingDTO.SparePartsAccessoriesRiskItem.SparePartsAndAccessories sparePartsAndAccessories= new RatingDTO.SparePartsAccessoriesRiskItem.SparePartsAndAccessories(
                            vehicleCover,
                            ratingCode,
                            sumInsured,
                            party
                    );

                    List<RatingDTO.PremiumDetails> premiumDetails = List.of(new RatingDTO.PremiumDetails(
                                    "Expiring Premium",
                                    BigDecimal.ZERO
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

                    RatingDTO.RenewalFactors renewalFactors = new RatingDTO.RenewalFactors(
                            underwritingDetails.activeRenewalMultiplier()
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

    public static void overrideRiskItem(RatingDTO.RiskItem riskItem, OverrideDetails overrideDetails) {
        riskItem.setOverrideDetails(
                new RatingDTO.OverrideDTO(
                        overrideDetails.fACompanyPremium(),
                        overrideDetails.fAFENZLevy(),
                        overrideDetails.fAInvoiceGST(),
                        overrideDetails.fAInvoicePremium(),
                        overrideDetails.fAServiceMargin(),
                        overrideDetails.fAUnderwriterPremium()
                )
        );
    }

    private static List<RatingDTO.Extension> addExtensions(
            Integer partyAge,
            Collection<TrailerExposureQuote> trailerExposures,
            Collection<PartsAccessoriesLocationExposureQuote> partsAccessoriesLocationExposures,
            RoadsideAssistanceExposureQuote roadsideAssistance
    ) {
        List<RatingDTO.Extension> extensions = new ArrayList<>();

        if (roadsideAssistance != null) {
            extensions.add(
                    constructRoadsideAssistanceExtension(roadsideAssistance)
            );
        }

        if (!trailerExposures.isEmpty()) {
            extensions.add(
                    constructTrailerExtensions(partyAge, trailerExposures)
            );
        }

        if (!partsAccessoriesLocationExposures.isEmpty()) {
            extensions.add(
                    constructLocationExtensions(
                            partyAge,
                            partsAccessoriesLocationExposures
                    )
            );
        }
        return extensions;
    }

    private static RatingDTO.RoadsideAssistanceExtension constructRoadsideAssistanceExtension(
            RoadsideAssistanceExposureQuote roadsideAssistance
    ) {
        RatingDTO.RoadsideAssistanceExtension roadsideAssistanceExtension = new RatingDTO.RoadsideAssistanceExtension();

        RoadsideAssistanceExposureQuote.RoadsideAssistanceExposureQuoteData roadsideAssistanceData = roadsideAssistance.data();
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


    public static RatingDTO constructClassicRatingDto(ClassicCoverQuote quote,  RoadsideAssistanceExposureQuote roadsideAssistance, String policyTransactionType, ResourceVariables resourceVariables) {
        List<RatingDTO.RiskItem> riskItemDTOs = new ArrayList<>();

        AtomicInteger currentMinAge = new AtomicInteger(100);
        quote.classicVehicleExposures().forEach(exposure -> {
                    String quoteType = QuoteTypeHelper.getClassicCoverQuoteType(exposure);
                    String vehicleCover = EnumQuoteTypeClassicCover.getCoverByValue(quoteType);
                    ULID accountLocator = quote.accountLocator();
                    riskItemDTOs.add(
                            constructVehicleRiskItem(
                                    exposure.data().vehicleDetails(),
                                    accountLocator,
                                    vehicleCover,
                                    exposure.locator().toString())
                    );

                    Integer age = RatingUtils.getPartyAge(accountLocator, exposure.data().vehicleDetails());

                    if (age != null && age < currentMinAge.get()) {
                        currentMinAge.set(age);
                    }
                }
        );

        int partyAge = currentMinAge.get();
        List<RatingDTO.Extension> extensionDTOs = addExtensions(
                partyAge,
                quote.trailerExposures(),
                quote.partsAccessoriesLocationExposures(),
                roadsideAssistance
        );

        Instant startInstant = quote.startTime().orElseThrow();
        OffsetDateTime endTime = Optional.ofNullable(quote.endTime())
                .map(end -> end.get().atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime())
                .orElse(startInstant.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime().plusYears(1));
        return RatingUtils.constructRatingDTO(
                quote.locator().toString(),
                EnumProductType.CLASSIC.getValue(),
                resourceVariables.RATING_MODEL(),
                resourceVariables.RATING_VERSION(),
                resourceVariables.CURRENCY(),
                EnumProductPolicyWording.CLASSIC.getValue(),
                startInstant.atZone(ZoneId.of("Pacific/Auckland")).toLocalDate(),
                startInstant.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime(),
                endTime,
                policyTransactionType,
                extensionDTOs,
                riskItemDTOs
        );
    }

    public static RatingDTO constructPrestigeRatingDto(PrestigeCoverQuote quote, ULID quoteLocator, RoadsideAssistanceExposureQuote roadsideAssistance, List<RatingDTO.RiskItem> riskItemDTOs, ResourceVariables resourceVariables) {
        AtomicInteger currentMinAge = new AtomicInteger(100);
        quote.prestigeVehicleExposures().forEach(exposure -> {
                    String quoteType = QuoteTypeHelper.getPrestigeCoverQuoteType(exposure);
                    String vehicleCover = EnumQuoteTypePrestigeCover.getCoverByValue(quoteType);
                    ULID accountLocator = quote.accountLocator();
                    riskItemDTOs.add(
                            constructVehicleRiskItem(
                                    exposure.data().vehicleDetails(),
                                    accountLocator,
                                    vehicleCover,
                                    exposure.locator().toString())
                    );

                    Integer age = RatingUtils.getPartyAge(accountLocator, exposure.data().vehicleDetails());

                    if (age != null && age < currentMinAge.get()) {
                        currentMinAge.set(age);
                    }
                }
        );

        int partyAge = currentMinAge.get();
        List<RatingDTO.Extension> extensionDTOs = addExtensions(
                partyAge,
                quote.trailerExposures(),
                quote.partsAccessoriesLocationExposures(),
                roadsideAssistance
        );

        Instant startInstant = quote.startTime().orElseThrow();
        OffsetDateTime endTime = Optional.ofNullable(quote.endTime())
                .map(end -> end.get().atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime().plusYears(1))
                .orElse(startInstant.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime().plusYears(1));
        return RatingUtils.constructRatingDTO(
                quoteLocator.toString(),
                EnumProductType.PRESTIGE.getValue(),
                resourceVariables.RATING_MODEL(),
                resourceVariables.RATING_VERSION(),
                resourceVariables.CURRENCY(),
                EnumProductPolicyWording.PRESTIGE.getValue(),
                startInstant.atZone(ZoneId.of("Pacific/Auckland")).toLocalDate(),
                startInstant.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime(),
                endTime,
                quote.data().policyTransactionType(),
                extensionDTOs,
                riskItemDTOs
        );
    }

    public static RatingDTO constructMotorcycleRatingDTO(MotorcycleCoverQuote quote, ULID quoteLocator, RoadsideAssistanceExposureQuote roadsideAssistance, List<RatingDTO.RiskItem> riskItemDTOs, ResourceVariables resourceVariables) {
        AtomicInteger currentMinAge = new AtomicInteger(100);
        quote.motorcycleVehicleExposures().forEach(exposure -> {
                    String quoteType = QuoteTypeHelper.getMotorcycleCoverQuoteType(exposure);
                    String vehicleCover = EnumQuoteTypeMotorcycleCover.getCoverByValue(quoteType);
                    ULID accountLocator = quote.accountLocator();
                    riskItemDTOs.add(
                            constructVehicleRiskItem(
                                    exposure.data().vehicleDetails(),
                                    accountLocator,
                                    vehicleCover,
                                    exposure.locator().toString())
                    );

                    Integer age = RatingUtils.getPartyAge(accountLocator, exposure.data().vehicleDetails());

                    if (age != null && age < currentMinAge.get()) {
                        currentMinAge.set(age);
                    }
                }
        );

        int partyAge = currentMinAge.get();
        List<RatingDTO.Extension> extensionsDTOs = addExtensions(
                partyAge,
                quote.trailerExposures(),
                quote.partsAccessoriesLocationExposures(),
                roadsideAssistance
        );

        Instant startInstant = quote.startTime().orElseThrow();
        OffsetDateTime endTime = Optional.ofNullable(quote.endTime())
                .map(end -> end.get().atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime().plusYears(1))
                .orElse(startInstant.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime().plusYears(1));
        return RatingUtils.constructRatingDTO(
                quoteLocator.toString(),
                EnumProductType.MOTORCYCLE.getValue(),
                resourceVariables.RATING_MODEL(),
                resourceVariables.RATING_VERSION(),
                resourceVariables.CURRENCY(),
                EnumProductPolicyWording.MOTORCYCLE.getValue(),
                startInstant.atZone(ZoneId.of("Pacific/Auckland")).toLocalDate(),
                startInstant.atZone(ZoneId.of("Pacific/Auckland")).toOffsetDateTime(),
                endTime,
                quote.data().policyTransactionType(),
                extensionsDTOs,
                riskItemDTOs
        );
    }

    private List<RatingItem> constructCharges(RatingResult.RiskItem riskItem, ULID exposureLocator, String policyTransactionType, LocalDate startDate, LocalDate endDate, BigDecimal brokerageRate, String ratingCategoryDescription, Optional<String> vehicleShortCode) throws CustomExceptions.InvalidPremiumDetailException {
        List<RatingItem> ratingItems = new ArrayList<>();
        RatingResult.PremiumDetails bookPremiumDetails = getPremiumDetails(riskItem, "Book");
        RatingResult.PremiumDetails renewalBookPremiumDetails = getPremiumDetails(riskItem, "Renewal Book");
        RatingResult.PremiumDetails futureAnnualPremiumDetails = getPremiumDetails(riskItem, "Future Annual Premium");

        addRatingItemAmount(ratingItems, exposureLocator, ChargeType.standardExcess,
                riskItem.getVehicle().getStandardExcess(), ratingCategoryDescription);
        addBookCharges(exposureLocator, ratingItems, bookPremiumDetails, ratingCategoryDescription);
        addExpiringCharges(exposureLocator, policyTransactionType, ratingItems, bookPremiumDetails,
                renewalBookPremiumDetails, ratingCategoryDescription);
        addRenewalBookCharges(exposureLocator, ratingItems, renewalBookPremiumDetails, ratingCategoryDescription);
        addRenewalFactors(exposureLocator, ratingItems, riskItem.getRenewalFactors(), ratingCategoryDescription);
        addAdjustments(exposureLocator, ratingItems, riskItem.getPremiumAdjustments(), ratingCategoryDescription);
        addFutureAnnualCharges(exposureLocator, ratingItems, futureAnnualPremiumDetails, riskItem.getOverrideDetails(),
                ratingCategoryDescription);
        addProRataTransactionalCharges(ratingItems, startDate, endDate, ratingCategoryDescription);
        addTransactionalCharges(ratingItems, brokerageRate, ratingCategoryDescription, vehicleShortCode);

        return ratingItems;
    }

    private static void offsetRates(List<RatingItem> ratingItems) {
        // Divide normal handling charges by 365 to offset duration basis(days)
        ratingItems.stream()
                .filter(item -> item.chargeType().handling().equals(ChargeHandling.normal))
                .forEach(item -> {
                    BigDecimal updatedRate = item.rate().orElse(BigDecimal.ZERO)
                            .divide(new BigDecimal("365"), 10, RoundingMode.HALF_UP);
                    int index = ratingItems.indexOf(item);
                    ratingItems.set(index, item.toBuilder().rate(updatedRate).build());
                });
    }

    private List<RatingItem> constructCharges(RatingResult.SparePartsAccessoriesRiskItem riskItem, ULID exposureLocator, String policyTransactionType, LocalDate startDate, LocalDate endDate, BigDecimal brokerageRate, String ratingCategoryDescription, Optional<String> partsAndAccessoriesShortCode) throws CustomExceptions.InvalidPremiumDetailException {
        List<RatingItem> ratingItems = new ArrayList<>();

        RatingResult.PremiumDetails bookPremiumDetails = getPremiumDetails(riskItem, "Book");
        RatingResult.PremiumDetails renewalBookPremiumDetails = getPremiumDetails(riskItem, "Renewal Book");
        RatingResult.PremiumDetails futureAnnualPremiumDetails = getPremiumDetails(riskItem, "Future Annual Premium");

        addRatingItemAmount(ratingItems, exposureLocator, ChargeType.standardExcess,
                riskItem.getSparePartsAndAccessories().getStandardExcess(), ratingCategoryDescription);
        addBookCharges(exposureLocator, ratingItems, bookPremiumDetails, ratingCategoryDescription);
        addExpiringCharges(exposureLocator, policyTransactionType, ratingItems, bookPremiumDetails,
                renewalBookPremiumDetails, ratingCategoryDescription);
        addRenewalBookCharges(exposureLocator, ratingItems, renewalBookPremiumDetails, ratingCategoryDescription);
        addRenewalFactors(exposureLocator, ratingItems, riskItem.getRenewalFactors(), ratingCategoryDescription);
        addAdjustments(exposureLocator, ratingItems, riskItem.getPremiumAdjustments(), ratingCategoryDescription);
        addFutureAnnualCharges(exposureLocator, ratingItems, futureAnnualPremiumDetails, riskItem.getOverrideDetails(),
                ratingCategoryDescription);
        addProRataTransactionalCharges(ratingItems, startDate, endDate, ratingCategoryDescription);
        addTransactionalCharges(ratingItems, brokerageRate, ratingCategoryDescription, partsAndAccessoriesShortCode);

        return ratingItems;
    }

    private static RatingResult.PremiumDetails getPremiumDetails(RatingResult.RiskItem riskItem, String premiumDetailType) throws CustomExceptions.InvalidPremiumDetailException {
        Optional<RatingResult.PremiumDetails> bookPremiumDetailsOpt = riskItem.getPremiumDetails().stream()
                .filter(detail -> premiumDetailType.equals(detail.getType()))
                .map(detail -> (RatingResult.PremiumDetails) detail)
                .findFirst();

        if (bookPremiumDetailsOpt.isPresent()) {
            return bookPremiumDetailsOpt.get();
        } else {
            throw new CustomExceptions.InvalidPremiumDetailException("Premium detail type "+ premiumDetailType + " not found");
        }
    }

    private static RatingResult.PremiumDetails getPremiumDetails(RatingResult.SparePartsAccessoriesRiskItem riskItem, String premiumDetailType) throws CustomExceptions.InvalidPremiumDetailException {
        Optional<RatingResult.PremiumDetails> bookPremiumDetailsOpt = riskItem.getPremiumDetails().stream()
                .filter(detail -> premiumDetailType.equals(detail.getType()))
                .map(detail -> (RatingResult.PremiumDetails) detail)
                .findFirst();

        if (bookPremiumDetailsOpt.isPresent()) {
            return bookPremiumDetailsOpt.get();
        } else {
            throw new CustomExceptions.InvalidPremiumDetailException("Premium detail type "+ premiumDetailType + " not found");
        }
    }

    private void addFutureAnnualChargesTotal(List<RatingItem> ratingItems, ULID quoteLocator, String ratingCategoryDescription) {
        Map<ChargeType, ChargeType> futureAnnualChargeTypes = Map.of(
                ChargeType.fAUnderwriterPremium, ChargeType.fAUnderwriterPremiumTotal,
                ChargeType.fAServiceMargin,ChargeType.fAServiceMarginTotal,
                ChargeType.fACompanyPremium,ChargeType.fACompanyPremiumTotal,
                ChargeType.fAFENZLevy,ChargeType.fAFENZLevyTotal,
                ChargeType.fAInvoiceGST,ChargeType.fAInvoiceGSTTotal,
                ChargeType.fAInvoicePremium, ChargeType.fAInvoicePremiumTotal
        );

        futureAnnualChargeTypes.forEach((chargeType, chargeTypeTotal) -> {
            BigDecimal total;

            total = ratingItems.stream()
                    .filter(item -> item.chargeType().equals(chargeType))
                    .map(RatingItem::amount)
                    .flatMap(Optional::stream)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            addRatingItemAmount(ratingItems, quoteLocator, chargeTypeTotal,
                    total.setScale(2, RoundingMode.HALF_UP), "Policy");
        });
    }


    private void addTransactionalChargesTotal(List<RatingItem> ratingItems, ULID quoteLocator, String ratingCategoryDescription) {
        Map<ChargeType, ChargeType> transactionalChargeTypes = Map.ofEntries(
                Map.entry(ChargeType.underwriterCommissionRate, ChargeType.underwriterCommissionRateTotal),
                Map.entry(ChargeType.brokerageRate, ChargeType.brokerageRateTotal),
                Map.entry(ChargeType.brokerageGST, ChargeType.brokerageGSTTotal),
                Map.entry(ChargeType.referralPartnerCommissionRate, ChargeType.referralPartnerCommissionRateTotal),
                Map.entry(ChargeType.referralPartnerAmount, ChargeType.referralPartnerAmountTotal),
                Map.entry(ChargeType.referralPartnerGST, ChargeType.referralPartnerGSTTotal)
        );

        Map<ChargeType, ChargeType> proratableChargeTypes = Map.ofEntries(
                Map.entry(ChargeType.underwriterPremium, ChargeType.underwriterPremiumTotal),
                Map.entry(ChargeType.serviceMargin, ChargeType.serviceMarginTotal),
                Map.entry(ChargeType.brokerageAmount, ChargeType.brokerageAmountTotal),
                Map.entry(ChargeType.companyPremium, ChargeType.companyPremiumTotal),
                Map.entry(ChargeType.fENZLevy, ChargeType.fENZLevyTotal),
                Map.entry(ChargeType.invoiceGST, ChargeType.invoiceGSTTotal),
                Map.entry(ChargeType.invoicePremium, ChargeType.invoicePremiumTotal),
                Map.entry(ChargeType.underwriterCommissionAmount, ChargeType.underwriterCommissionAmountTotal),
                Map.entry(ChargeType.underwriterCommissionGST, ChargeType.underwriterCommissionGSTTotal),
                Map.entry(ChargeType.insurerNetPremium, ChargeType.insurerNetPremiumTotal),
                Map.entry(ChargeType.insurerFENZLevy, ChargeType.insurerFENZLevyTotal),
                Map.entry(ChargeType.insurerGST, ChargeType.insurerGSTTotal),
                Map.entry(ChargeType.insurerTotal, ChargeType.insurerTotalTotal)
        );

        transactionalChargeTypes.forEach((chargeType, chargeTypeTotal) -> {
            BigDecimal total;

            total = ratingItems.stream()
                    .filter(item -> item.chargeType().equals(chargeType))
                    .map(item -> item.amount().orElse(BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            addRatingItemAmount(ratingItems, quoteLocator, chargeTypeTotal, total, "Policy");
        });

        proratableChargeTypes.forEach((chargeType, chargeTypeTotal) -> {
            BigDecimal total;
            total = ratingItems.stream()
                    .filter(item -> item.chargeType().equals(chargeType))
                    .map(item -> item.rate().orElse(BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            addRatingItemRate(
                    ratingItems, quoteLocator, chargeTypeTotal, total, "Policy");
        });
    }

    private void addBookCharges(ULID exposureLocator, List<RatingItem> ratingItems, RatingResult.PremiumDetails premiumDetails, String ratingCategoryDescription) {
        Map<ChargeType, BigDecimal> chargeTypeAmountMap = Map.of(
                ChargeType.bookUnderwriterPremium, premiumDetails.getUnderwriterPremium(),
                ChargeType.bookServiceMargin, premiumDetails.getServiceMargin(),
                ChargeType.bookCompanyPremium, premiumDetails.getCompanyPremium(),
                ChargeType.bookFENZLevy, premiumDetails.getfENZLevy(),
                ChargeType.bookInvoiceGST, premiumDetails.getInvoiceGST(),
                ChargeType.bookInvoicePremium, premiumDetails.getInvoicePremium()
        );
        chargeTypeAmountMap.forEach((chargeType, amount) -> {
                    addRatingItemAmount(ratingItems, exposureLocator, chargeType, amount, ratingCategoryDescription);
                }
        );
    }

    private void addExpiringCharges(ULID exposureLocator, String policyTransactionType, List<RatingItem> ratingItems, RatingResult.PremiumDetails bookPremiumDetails, RatingResult.PremiumDetails renewalBookPremiumDetails, String ratingCategoryDescription) throws CustomExceptions.InvalidPremiumDetailException {
        RatingResult.PremiumDetails premiumDetails = switch (policyTransactionType) {
            case "New Business", "Endorsement" -> bookPremiumDetails;
            case "Renewals" -> renewalBookPremiumDetails;
            default -> throw new CustomExceptions.InvalidPremiumDetailException("Invalid policy transaction type");
        };

        addExpiringCharges(exposureLocator, ratingItems, premiumDetails, ratingCategoryDescription);
    }

    private void addExpiringCharges(ULID exposureLocator, List<RatingItem> ratingItems, RatingResult.PremiumDetails premiumDetails, String ratingCategoryDescription) {
        Map<ChargeType, BigDecimal> chargeTypeAmountMap = Map.of(
                ChargeType.expiringUnderwriterPremium, premiumDetails.getUnderwriterPremium(),
                ChargeType.expiringServiceMargin, premiumDetails.getServiceMargin(),
                ChargeType.expiringCompanyPremium, premiumDetails.getCompanyPremium(),
                ChargeType.expiringFENZLevy, premiumDetails.getfENZLevy(),
                ChargeType.expiringInvoiceGST, premiumDetails.getInvoiceGST(),
                ChargeType.expiringInvoicePremium, premiumDetails.getInvoicePremium()
        );
        chargeTypeAmountMap.forEach((chargeType, amount) -> {
                    addRatingItemAmount(ratingItems, exposureLocator, chargeType, amount, ratingCategoryDescription);
                }
        );
    }

    private void addRenewalBookCharges(ULID exposureLocator, List<RatingItem> ratingItems, RatingResult.PremiumDetails premiumDetails, String ratingCategoryDescription) {
        Map<ChargeType, BigDecimal> chargeTypeAmountMap = Map.of(
                ChargeType.renewalBookUnderwriterPremium, premiumDetails.getUnderwriterPremium(),
                ChargeType.renewalBookServiceMargin, premiumDetails.getServiceMargin(),
                ChargeType.renewalBookCompanyPremium, premiumDetails.getCompanyPremium(),
                ChargeType.renewalBookFENZLevy, premiumDetails.getfENZLevy(),
                ChargeType.renewalBookInvoiceGST, premiumDetails.getInvoiceGST(),
                ChargeType.renewalBookInvoicePremium, premiumDetails.getInvoicePremium()
        );
        chargeTypeAmountMap.forEach((chargeType, amount) -> {
                    addRatingItemAmount(ratingItems, exposureLocator, chargeType, amount, ratingCategoryDescription);
                }
        );
    }

    private void addFutureAnnualCharges(ULID exposureLocator, List<RatingItem> ratingItems, RatingResult.PremiumDetails premiumDetails, Optional<RatingResult.OverrideResult> overrideDetails, String ratingCategoryDescription) {
        Map<ChargeType, BigDecimal> chargesMap = Map.of(
                ChargeType.fAUnderwriterPremium, premiumDetails.getUnderwriterPremium(),
                ChargeType.fAServiceMargin, premiumDetails.getServiceMargin(),
                ChargeType.fACompanyPremium, premiumDetails.getCompanyPremium(),
                ChargeType.fAFENZLevy, premiumDetails.getfENZLevy(),
                ChargeType.fAInvoiceGST, premiumDetails.getInvoiceGST(),
                ChargeType.fAInvoicePremium, premiumDetails.getInvoicePremium()
        );

        if (overrideDetails != null && overrideDetails.isPresent()) {
            RatingResult.OverrideResult details = overrideDetails.get();
            chargesMap = Map.of(
                    ChargeType.fAUnderwriterPremium, details.getfAUnderwriterPremium(),
                    ChargeType.fAServiceMargin, details.getfAServiceMargin(),
                    ChargeType.fACompanyPremium, details.getfACompanyPremium(),
                    ChargeType.fAFENZLevy, details.getfAFENZLevy(),
                    ChargeType.fAInvoiceGST, details.getfAInvoiceGST(),
                    ChargeType.fAInvoicePremium, details.getfAInvoicePremium()
            );
        }

        chargesMap.forEach((chargeType, amount) -> {
                    addRatingItemAmount(ratingItems, exposureLocator, chargeType, amount, ratingCategoryDescription);
                }
        );
    }

    private void addFutureAnnualChargesForRoadsideAssistance(
            ULID exposureLocator,
            Optional<RatingDTO.OverrideDTO> roadsideAssistanceOverrideDetails,
            List<RatingItem> ratingItems,
            RatingResult.PremiumDetails premiumDetails,
            String ratingCategoryDescription
    ) {
        Map<ChargeType, BigDecimal> chargeMap = Map.of(
                ChargeType.fAUnderwriterPremium, premiumDetails.getUnderwriterPremium(),
                ChargeType.fAServiceMargin, premiumDetails.getServiceMargin(),
                ChargeType.fACompanyPremium, premiumDetails.getCompanyPremium(),
                ChargeType.fAInvoiceGST, premiumDetails.getInvoiceGST(),
                ChargeType.fAInvoicePremium, premiumDetails.getInvoicePremium()
        );

        if (roadsideAssistanceOverrideDetails != null && roadsideAssistanceOverrideDetails.isPresent()) {
            chargeMap = Map.of(
                    ChargeType.fAUnderwriterPremium, roadsideAssistanceOverrideDetails.get().getfAUnderwriterPremium(),
                    ChargeType.fAServiceMargin, roadsideAssistanceOverrideDetails.get().getfAServiceMargin(),
                    ChargeType.fACompanyPremium, roadsideAssistanceOverrideDetails.get().getfACompanyPremium(),
                    ChargeType.fAInvoiceGST, roadsideAssistanceOverrideDetails.get().getfAInvoiceGST(),
                    ChargeType.fAInvoicePremium, roadsideAssistanceOverrideDetails.get().getfAInvoicePremium()
            );
        }

        chargeMap.forEach((chargeType, amount) -> {
                    addRatingItemAmount(ratingItems, exposureLocator, chargeType, amount, "Roadside Assistance, " + ratingCategoryDescription);
                }
        );
    }

    private void addRenewalFactors(ULID exposureLocator, List<RatingItem> ratingItems, RatingResult.RenewalFactors renewalFactors, String ratingCategoryDescription) {
        Map.of(
                ChargeType.inflightRenewalMultiplier, renewalFactors.getInflightRenewalMultiplier(),
                ChargeType.activeRenewalMultiplier, renewalFactors.getActiveRenewalMultiplier(),
                ChargeType.expiringGapToBook, renewalFactors.getExpiringGapToBook(),
                ChargeType.renewalBookGapToBook, renewalFactors.getRenewalBookGapToBook(),
                ChargeType.fAPGapToBook, renewalFactors.getfAPGapToBook()
        ).forEach((chargeType, amount) -> {
                    addRatingItemAmount(ratingItems, exposureLocator, chargeType, amount, ratingCategoryDescription);
                }
        );
    }

    private void addAdjustments(ULID exposureLocator, List<RatingItem> ratingItems, RatingResult.PremiumAdjustments premiumAdjustments, String ratingCategoryDescription) {
        Map.of(
                ChargeType.claimsAdjustment, premiumAdjustments.getClaimsAdjustment(),
                ChargeType.underwriterPremiumAdjustment, premiumAdjustments.getUnderwriterPremiumAdjustment(),
                ChargeType.packageDiscount, premiumAdjustments.getPackageDiscount(),
                ChargeType.serviceMarginAdjustment, premiumAdjustments.getServiceMarginAdjustment()
        ).forEach((chargeType, amount) -> {
                    addRatingItemAmount(
                            ratingItems, exposureLocator, chargeType,
                            amount.multiply(new BigDecimal("100")), ratingCategoryDescription
                    );
                }
        );
    }

    private String withPrefix(String prefix, String baseCategory) {
        if (baseCategory == null || baseCategory.isBlank()) {
            return prefix;
        }

        // Avoid adding prefix if it's already present
        if (baseCategory.startsWith(prefix) ||
                baseCategory.startsWith("TRL") ||
                baseCategory.startsWith("Location") ||
                baseCategory.startsWith("Roadside Assistance")) {
            return baseCategory;
        }

        return prefix + ", " + baseCategory;
    }

    private void addExtensionCharges(List<RatingItem> ratingItems, String policyTransactionType,
                                     List<RatingResult.Extension> extensions,
                                     Optional<ULID> roadSideAssistanceLocator,
                                     Optional<RatingDTO.OverrideDTO> roadsideAssistanceOverrideDetails,
                                     LocalDate startDate, LocalDate endDate, BigDecimal brokerageRate,
                                     Boolean locationExposureUIFlag, Boolean trailerExposuresUIFlags,
                                     String ratingCategoryDescription, Optional<String> trailerShortCode,
                                     Optional<String> partsAndAccessoriesShortCode, String roadsideShortCode) {
        if (trailerExposuresUIFlags) {
            extensions.stream()
                    .filter(extension -> "Trailer Extension".equals(extension.getType()))
                    .map(extension -> (RatingResult.TrailerExtension) extension)
                    .forEach(extension -> {
                        extension.getRiskItems().forEach(riskItem -> {
                            String baseCategory = riskItem.getVehicle().getRatingCategoryDescription();
                            addRatingItems(ratingItems, policyTransactionType, riskItem, startDate, endDate, brokerageRate, withPrefix("TRL", baseCategory), trailerShortCode);
                        });
                    });
        }

        if (locationExposureUIFlag) {
            extensions.stream()
                    .filter(extension -> "Spare Parts & Accessories".equals(extension.getType()))
                    .map(extension -> (RatingResult.SparePartsAccessoriesExtension) extension)
                    .forEach(extension -> {
                        extension.getRiskItems().forEach(riskItem -> {
                            String baseCategory = (((RatingResult.SparePartsAccessoriesRiskItem) riskItem).getSparePartsAndAccessories()).getRatingCategoryDescription();
                            addRatingItems(ratingItems, policyTransactionType, riskItem, startDate, endDate, brokerageRate, withPrefix("Location", baseCategory), partsAndAccessoriesShortCode);
                        });
                    });
        }

        roadSideAssistanceLocator.ifPresent(roadsideAssistanceLocatorValue -> extensions.stream()
                .filter(extension -> "Roadside Assistance".equals(extension.getType()))
                .map(extension -> (RatingResult.RoadsideAssistanceExtension) extension)
                .forEach(extension -> {

                    extension.getPremiumDetails().forEach(premiumDetails -> {
                        addFutureAnnualChargesForRoadsideAssistance(roadsideAssistanceLocatorValue, roadsideAssistanceOverrideDetails, ratingItems, premiumDetails, ratingCategoryDescription);
                        addTransactionalChargesForRoadSideAssistance(roadsideAssistanceLocatorValue, ratingItems, brokerageRate, ratingCategoryDescription, roadsideShortCode);
                    });
                }));
    }

    private void addRatingItems(List<RatingItem> ratingItems, String policyTransactionType, RatingResult.SparePartsAccessoriesRiskItem riskItem, LocalDate startDate, LocalDate endDate, BigDecimal brokerageRate, String ratingCategoryDescription, Optional<String> partsAndAccesoriesShortCode ) {
        try {
            ratingItems.addAll(constructCharges(riskItem, ULID.from(riskItem.getNumber()), policyTransactionType, startDate, endDate, brokerageRate, ratingCategoryDescription, partsAndAccesoriesShortCode));
        } catch (CustomExceptions.InvalidPremiumDetailException e) {
            throw new RuntimeException(e);
        }
    }

    private void addRatingItems(List<RatingItem> ratingItems, String policyTransactionType, RatingResult.RiskItem riskItem, LocalDate startDate, LocalDate endDate, BigDecimal brokerageRate, String ratingCategoryDescription, Optional<String> shortCode ) {
        try {
            ratingItems.addAll(constructCharges(riskItem, ULID.from(riskItem.getNumber()), policyTransactionType, startDate, endDate, brokerageRate, ratingCategoryDescription, shortCode));
        } catch (CustomExceptions.InvalidPremiumDetailException e) {
            throw new RuntimeException(e);
        }
    }

    private void addVehicleRiskCharges(List<RatingItem> ratingItems, String policyTransactionType, List<RatingResult.RiskItem> riskItems, LocalDate startDate, LocalDate endDate, BigDecimal brokerageRate, Optional<String> vehicleShortCode) {
        riskItems.forEach(riskItem -> {
            addRatingItems(ratingItems, policyTransactionType, riskItem, startDate, endDate, brokerageRate, withPrefix("Vehicle", riskItem.getVehicle().getRatingCategoryDescription()), vehicleShortCode);
        });
    }

    public List<RatingItem> constructRatingItems(
            ULID quoteLocator,
            String policyTransactionType,
            RatingResult ratingResult,
            List<RatingResult.RiskItem> riskItems,
            Optional<ULID> roadsideAssistanceLocator,
            Optional<RatingDTO.OverrideDTO> roadsideAssistanceOverrideDetails,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal brokerageRate,
            Boolean locationExposureUIFlag,
            Boolean trailerExposuresUIFlags,
            Optional<String> vehicleShortCode,
            Optional<String> trailerShortCode,
            Optional<String> partsAndAccessoriesShortCode,
            String roadsideShortCode) {
        List<RatingItem> ratingItems = new ArrayList<>();
        addVehicleRiskCharges(ratingItems, policyTransactionType, riskItems, startDate, endDate, brokerageRate, vehicleShortCode);

        List<RatingResult.Extension> extensions = ratingResult.getPolicy().getExtensions();

        addExtensionCharges(ratingItems, policyTransactionType, extensions,
                roadsideAssistanceLocator, roadsideAssistanceOverrideDetails,
                startDate, endDate, brokerageRate,
                locationExposureUIFlag, trailerExposuresUIFlags,
                riskItems.get(0).getVehicle().getRatingCategoryDescription(),
                trailerShortCode, partsAndAccessoriesShortCode, roadsideShortCode);

        addFutureAnnualChargesTotal(ratingItems, quoteLocator, riskItems.get(0).getVehicle().getRatingCategoryDescription());
        addTransactionalChargesTotal(ratingItems, quoteLocator, riskItems.get(0).getVehicle().getRatingCategoryDescription());

        offsetRates(ratingItems);

        return ratingItems;
    }

    private void addProRataTransactionalCharges(List<RatingItem> ratingItems, LocalDate startDate, LocalDate endDate, String ratingCategoryDescription) {
        Map<ChargeType, ChargeType> chargeTypestoApplyProRata = Map.of(
                ChargeType.fAUnderwriterPremium, ChargeType.underwriterPremium,
                ChargeType.fAServiceMargin,ChargeType.serviceMargin,
                ChargeType.fACompanyPremium,ChargeType.companyPremium,
                ChargeType.fAFENZLevy,ChargeType.fENZLevy,
                ChargeType.fAInvoiceGST,ChargeType.invoiceGST,
                ChargeType.fAInvoicePremium, ChargeType.invoicePremium
        );
        List<RatingItem> ratingItemsSnapshot = new ArrayList<>(ratingItems);

        chargeTypestoApplyProRata.forEach((chargeType, transactionalChargeType) -> {
            ratingItemsSnapshot.stream()
                    .filter(item -> item.chargeType().equals(chargeType))
                    .forEach(item -> {
                        Optional<ULID> elementLocator = Optional.ofNullable(item.elementLocator());
                        BigDecimal amount = item.amount().orElse(BigDecimal.ZERO);

                        elementLocator.ifPresent(exposureLocator -> {
                            addRatingItemRate(ratingItems, exposureLocator, transactionalChargeType, amount, ratingCategoryDescription);
                        });
                    });
        });
    }

    private void addTransactionalCharges(List<RatingItem> ratingItems, BigDecimal brokerageRate,  String ratingCategoryDescription, Optional<String> shortCode) {
        String shortCodekey = shortCode.orElseThrow();

        TableRecordFetcher<CommissionRate> environmentVariableTable = resourceSelector.getTable(CommissionRate.class);

        ratingItems.stream()
                .collect(Collectors.groupingBy(RatingItem::elementLocator))
                .forEach((locator, items) -> {
                    BigDecimal underwriterPremium = items.stream()
                            .filter(item -> item.chargeType().equals(ChargeType.underwriterPremium))
                            .findFirst()
                            .map(item -> item.rate().orElseThrow()).orElseThrow();


                    BigDecimal companyPremium = items.stream()
                            .filter(item -> item.chargeType().equals(ChargeType.companyPremium))
                            .findFirst()
                            .map(item -> item.rate().orElseThrow()).orElseThrow();

                    BigDecimal fENZLevy = items.stream()
                            .filter(item -> item.chargeType().equals(ChargeType.fENZLevy))
                            .findFirst()
                            .map(item -> item.rate().orElse(BigDecimal.ZERO)).orElseThrow();

                    //TODO: Configure variability when clarified
                    BigDecimal rateGST = new BigDecimal("0.15");
                    // TODO: Configure when clarified
                    BigDecimal underwriterCommissionRate = environmentVariableTable.getRecord(CommissionRate.makeKey(shortCodekey)).orElseThrow().value();
                    addRatingItemAmount(ratingItems, locator, ChargeType.underwriterCommissionRate, underwriterCommissionRate, ratingCategoryDescription);

                    BigDecimal underwriterCommissionAmount = CalculationUtils.calculateUnderwriterCommissionAmount(underwriterPremium, underwriterCommissionRate);
                    addRatingItemRate(ratingItems, locator, ChargeType.underwriterCommissionAmount, underwriterCommissionAmount, ratingCategoryDescription);

                    BigDecimal underwriterCommissionGST = CalculationUtils.calculateUnderwriterCommissionGST(underwriterCommissionAmount , rateGST);
                    addRatingItemRate(ratingItems, locator, ChargeType.underwriterCommissionGST, underwriterCommissionGST, ratingCategoryDescription);

                    BigDecimal insurerNetPremium = CalculationUtils.calculateNetPremium(underwriterPremium, underwriterCommissionAmount);
                    addRatingItemRate(ratingItems, locator, ChargeType.insurerNetPremium, insurerNetPremium, ratingCategoryDescription);

                    addRatingItemRate(ratingItems, locator, ChargeType.insurerFENZLevy, fENZLevy, ratingCategoryDescription);

                    BigDecimal insurerGST = CalculationUtils.calculateInsurerGST(insurerNetPremium, fENZLevy, rateGST);
                    addRatingItemRate(ratingItems, locator, ChargeType.insurerGST, insurerGST, ratingCategoryDescription);

                    BigDecimal insurerTotal = CalculationUtils.calculateInsurerTotal(insurerNetPremium, fENZLevy, insurerGST);
                    addRatingItemRate(ratingItems, locator, ChargeType.insurerTotal, insurerTotal, ratingCategoryDescription);

                    addRatingItemAmount(ratingItems, locator, ChargeType.brokerageRate, brokerageRate, ratingCategoryDescription);

                    BigDecimal brokerageAmount = CalculationUtils.calculateBrokerageAmount(companyPremium, brokerageRate);
                    addRatingItemRate(ratingItems, locator, ChargeType.brokerageAmount, brokerageAmount, ratingCategoryDescription);

                    BigDecimal brokerageGST = CalculationUtils.calculateBrokerageGST(brokerageAmount, rateGST);
                    addRatingItemAmount(ratingItems, locator, ChargeType.brokerageGST, brokerageGST, ratingCategoryDescription);

                    // TODO: Configure when clarified
                    BigDecimal referralPartnerCommissionRate = new BigDecimal("0.225");
                    addRatingItemAmount(ratingItems, locator, ChargeType.referralPartnerCommissionRate, referralPartnerCommissionRate, ratingCategoryDescription);

                    BigDecimal referralPartnerAmount = CalculationUtils.calculateReferralPartnerAmount(companyPremium, referralPartnerCommissionRate);
                    addRatingItemAmount(ratingItems, locator, ChargeType.referralPartnerAmount, referralPartnerAmount, ratingCategoryDescription);

                    BigDecimal referralPartnerGST = CalculationUtils.calculateReferralPartnreGST(referralPartnerAmount, rateGST);
                    addRatingItemAmount(ratingItems, locator, ChargeType.referralPartnerGST, referralPartnerGST, ratingCategoryDescription);
                });
    }

    private void addTransactionalChargesForRoadSideAssistance(ULID locator, List<RatingItem> ratingItems, BigDecimal brokerageRate,  String ratingCategoryDescription, String roadsideShortCode) {
        TableRecordFetcher<CommissionRate> environmentVariableTable = resourceSelector.getTable(CommissionRate.class);
        String roadsideAssistanceCategory = "Roadside Assistance, " + ratingCategoryDescription;
        Map<ChargeType, ChargeType> chargeTypesToDirectlyMap = Map.of(
                ChargeType.fAUnderwriterPremium, ChargeType.underwriterPremium,
                ChargeType.fAServiceMargin,ChargeType.serviceMargin,
                ChargeType.fACompanyPremium,ChargeType.companyPremium,
                ChargeType.fAInvoiceGST,ChargeType.invoiceGST,
                ChargeType.fAInvoicePremium, ChargeType.invoicePremium
        );
        List<RatingItem> ratingItemsSnapshot = new ArrayList<>(ratingItems);

        chargeTypesToDirectlyMap.forEach((chargeType, proRataChargeType) -> {
            ratingItemsSnapshot.stream()
                    .filter(item -> item.chargeType().equals(chargeType) && item.elementLocator().equals(locator))
                    .forEach(item -> {
                        Optional<ULID> elementLocator = Optional.of(item.elementLocator());
                        BigDecimal amount = item.amount()
                                .orElse(BigDecimal.ZERO);

                        elementLocator.ifPresent(exposureLocator -> {
                            addRatingItemRate(ratingItems, exposureLocator, proRataChargeType, amount, roadsideAssistanceCategory);
                        });
                    });
        });

        BigDecimal[] premiums = new BigDecimal[2]; // Index 0 for underwriterPremium, 1 for companyPremium

        ratingItems.stream()
                .filter(item -> item.elementLocator().equals(locator))
                .forEach(item -> {
                    if (item.chargeType().equals(ChargeType.underwriterPremium)) {
                        premiums[0] = item.rate().orElseThrow();
                    } else if (item.chargeType().equals(ChargeType.companyPremium)) {
                        premiums[1] = item.rate().orElseThrow();
                    }
                });

        BigDecimal underwriterPremium = Optional.ofNullable(premiums[0]).orElseThrow();
        BigDecimal companyPremium = Optional.ofNullable(premiums[1]).orElseThrow();
//        CommissionRateVariables COM_VARS = resourceSelectorFactory.getSelector()

        //TODO: Configure variability when clarified
        BigDecimal rateGST = new BigDecimal("0.15");
        // TODO: Configure when clarified
        BigDecimal roadsideRate = environmentVariableTable.getRecord(CommissionRate.makeKey(roadsideShortCode)).orElseThrow().value();
        addRatingItemAmount(ratingItems, locator, ChargeType.underwriterCommissionRate, roadsideRate, roadsideAssistanceCategory);

        BigDecimal underwriterCommissionAmount = CalculationUtils.calculateUnderwriterCommissionAmount(underwriterPremium, roadsideRate);
        addRatingItemRate(ratingItems, locator, ChargeType.underwriterCommissionAmount, underwriterCommissionAmount, roadsideAssistanceCategory);

        BigDecimal underwriterCommissionGST = CalculationUtils.calculateUnderwriterCommissionGST(underwriterCommissionAmount , rateGST);
        addRatingItemRate(ratingItems, locator, ChargeType.underwriterCommissionGST, underwriterCommissionGST, roadsideAssistanceCategory);

        BigDecimal insurerNetPremium = CalculationUtils.calculateNetPremium(underwriterPremium, underwriterCommissionAmount);
        addRatingItemRate(ratingItems, locator, ChargeType.insurerNetPremium, insurerNetPremium, roadsideAssistanceCategory);

        BigDecimal insurerGST = CalculationUtils.calculateInsurerGST(insurerNetPremium, BigDecimal.ZERO, rateGST);
        addRatingItemRate(ratingItems, locator, ChargeType.insurerGST, insurerGST, roadsideAssistanceCategory);

        BigDecimal insurerTotal = CalculationUtils.calculateInsurerTotal(insurerNetPremium, BigDecimal.ZERO, insurerGST);
        addRatingItemRate(ratingItems, locator, ChargeType.insurerTotal, insurerTotal, roadsideAssistanceCategory);

        addRatingItemAmount(ratingItems, locator, ChargeType.brokerageRate, brokerageRate, roadsideAssistanceCategory);

        BigDecimal brokerageAmount = CalculationUtils.calculateBrokerageAmount(companyPremium, brokerageRate);
        addRatingItemRate(ratingItems, locator, ChargeType.brokerageAmount, brokerageAmount, roadsideAssistanceCategory);

        BigDecimal brokerageGST = CalculationUtils.calculateBrokerageGST(brokerageAmount, rateGST);
        addRatingItemAmount(ratingItems, locator, ChargeType.brokerageGST, brokerageGST, roadsideAssistanceCategory);

        // TODO: Configure when clarified
        BigDecimal referralPartnerCommissionRate = new BigDecimal("0.225");
        addRatingItemAmount(ratingItems, locator, ChargeType.referralPartnerCommissionRate, referralPartnerCommissionRate, roadsideAssistanceCategory);

        BigDecimal referralPartnerAmount = CalculationUtils.calculateReferralPartnerAmount(companyPremium, referralPartnerCommissionRate);
        addRatingItemAmount(ratingItems, locator, ChargeType.referralPartnerAmount, referralPartnerAmount, roadsideAssistanceCategory);

        BigDecimal referralPartnerGST = CalculationUtils.calculateReferralPartnreGST(referralPartnerAmount, rateGST);
        addRatingItemAmount(ratingItems, locator, ChargeType.referralPartnerGST, referralPartnerGST, roadsideAssistanceCategory);
    }

    static void addRatingItemAmount(List<RatingItem> ratingItems, ULID locator, ChargeType chargeType, BigDecimal amount, String ratingCategoryDescription) {
        ratingItems.add(RatingItem.builder()
                .elementLocator(locator)
                .amount(amount)
                .chargeType(chargeType)
                .tag(ratingCategoryDescription)
                .build()
        );
    }

    static void addRatingItemRate(List<RatingItem> ratingItems, ULID locator, ChargeType chargeType, BigDecimal rate, String ratingCategoryDescription) {
        ratingItems.add(RatingItem.builder()
                .elementLocator(locator)
                .rate(rate)
                .chargeType(chargeType)
                .tag(ratingCategoryDescription)
                .build()
        );
    }

    public static Map<String, RatingDTO.RiskItem> createRiskItemMap(RatingDTO ratingDto) {
        Map<String, RatingDTO.RiskItem> dtoRiskItemMap = new HashMap<>();

        RatingDTO.Policy policy = ratingDto.getPolicy();
        // For vehicle risk items
        for (RatingDTO.RiskItem riskItem : policy.getRiskItems()) {
            dtoRiskItemMap.put(riskItem.getNumber(), riskItem);
        }

        for (RatingDTO.ExtensionWithRiskItem extension : policy.getExtensionsWithRiskItems()) {
            for (Object obj : extension.getRiskItems()) {
                RatingDTO.RiskItem riskItem = (RatingDTO.RiskItem) obj;
                dtoRiskItemMap.put(riskItem.getNumber(), riskItem);
            }
        }

        return dtoRiskItemMap;
    }

    public static void updateResultRiskItems(RatingResult result, Map<String, RatingDTO.RiskItem> dtoRiskItemMap) {
        for (RatingResult.RiskItem resultRiskItem : result.getPolicy().getRiskItems()) {
            updateOverrideDetails(resultRiskItem, dtoRiskItemMap);
        }
    }

    public static void updateExtensionsRiskItems(RatingResult result, Map<String, RatingDTO.RiskItem> dtoRiskItemMap) {
        for (RatingResult.Extension extension : result.getPolicy().getExtensions()) {
            if (extension instanceof RatingResult.TrailerExtension) {
                updateRiskItems(((RatingResult.TrailerExtension) extension).getRiskItems(), dtoRiskItemMap);
            } else if (extension instanceof RatingResult.SparePartsAccessoriesExtension) {
                updateRiskItems(((RatingResult.SparePartsAccessoriesExtension) extension).getRiskItems(), dtoRiskItemMap);
            }
        }
    }

    private static void updateRiskItems(List<? extends RatingResult.RiskItem> riskItems, Map<String, RatingDTO.RiskItem> dtoRiskItemMap) {
        for (RatingResult.RiskItem riskItem : riskItems) {
            updateOverrideDetails(riskItem, dtoRiskItemMap);
        }
    }

    private static void updateOverrideDetails(RatingResult.RiskItem resultRiskItem, Map<String, RatingDTO.RiskItem> dtoRiskItemMap) {
        String resultNumber = resultRiskItem.getNumber();
        RatingDTO.RiskItem matchedDtoRiskItem = dtoRiskItemMap.get(resultNumber);

        if (matchedDtoRiskItem != null) {
            Optional<RatingDTO.OverrideDTO> overrideDetails = matchedDtoRiskItem.getOverrideDetails();
            if (overrideDetails.isPresent()) {
                RatingResult.OverrideResult overrideResult = createOverrideResult(overrideDetails.get());
                resultRiskItem.setOverrideDetails(Optional.of(overrideResult));
            }
        }
    }

    static RatingResult.OverrideResult createOverrideResult(RatingDTO.OverrideDTO overrideDetails) {
        RatingResult.OverrideResult overrideResult = new RatingResult.OverrideResult();
        overrideResult.setfACompanyPremium(overrideDetails.getfACompanyPremium());
        overrideResult.setfAFENZLevy(overrideDetails.getfAFENZLevy());
        overrideResult.setfAInvoiceGST(overrideDetails.getfAInvoiceGST());
        overrideResult.setfAInvoicePremium(overrideDetails.getfAInvoicePremium());
        overrideResult.setfAServiceMargin(overrideDetails.getfAServiceMargin());
        overrideResult.setfAUnderwriterPremium(overrideDetails.getfAUnderwriterPremium());
        return overrideResult;
    }

    public static List<RatingItem> constructReinstatedRatingItems(
            TransactionPricing transactionPricing,
            ULID segmentStaticLocator,
            ULID segmentLocator,
            Collection<Element> elements
    ) {
        List<RatingItem> ratingItems = new ArrayList<>();
        logger.info("Constructing Reinstatement Rating Items" + transactionPricing.toString());
        transactionPricing.items().stream()
                .filter(item -> item.handling().equals(ChargeHandling.flat))
                .forEach(item -> {
                    for (Element element : elements) {
                        if (item.elementStaticLocator().equals(element.staticLocator())) {
                            ULID itemLocator = element.locator();
                            addRatingItemAmount(
                                    ratingItems,
                                    itemLocator,
                                    ChargeType.valueOf(item.chargeType()),
                                    item.amount(),
                                    item.tag().orElseThrow()
                            );
                            break;
                        }
                    }

                    if (item.elementStaticLocator().equals(segmentStaticLocator)
                            && item.tag().orElseThrow().contains("Policy")) {
                        addRatingItemAmount(
                                ratingItems,
                                segmentLocator,
                                ChargeType.valueOf(item.chargeType()),
                                item.amount(),
                                item.tag().orElseThrow()
                        );
                    }
                });

        transactionPricing.items().stream()
                .filter(item -> item.handling().equals(ChargeHandling.normal))
                .forEach(item -> {
                    for (Element element : elements) {
                        if (item.elementStaticLocator().equals(element.staticLocator())) {
                            ULID itemLocator = element.locator();
                            addRatingItemRate(
                                    ratingItems,
                                    itemLocator,
                                    ChargeType.valueOf(item.chargeType()),
                                    item.rate(),
                                    item.tag().orElseThrow()
                            );
                            break;
                        }
                    }

                    if (item.elementStaticLocator().equals(segmentStaticLocator)
                            && item.tag().orElseThrow().contains("Policy")) {
                        addRatingItemRate(
                                ratingItems,
                                segmentLocator,
                                ChargeType.valueOf(item.chargeType()),
                                item.rate(),
                                item.tag().orElseThrow()
                        );
                    }
                });
        return ratingItems;
    }

}
