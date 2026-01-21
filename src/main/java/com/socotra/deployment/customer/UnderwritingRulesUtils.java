package com.socotra.deployment.customer;

import com.socotra.coremodel.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.time.Year;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Collection;

public class UnderwritingRulesUtils {
    private static final Logger logger = LoggerFactory.getLogger(UnderwritingRulesUtils.class);

    public enum ProductType {
        PRESTIGE, CLASSIC, MOTORCYCLE
    }

    public interface UnderwritingCondition {
        int getAuthorityLevel();
    }

    public static class VehicleKartTypeCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleKartTypeCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            String vehicleType = details.vehicleType();
            int level = 0;
            if (vehicleType != null && !vehicleType.isEmpty()) {
                if ("Kart".equalsIgnoreCase(vehicleType)) {
                    level =  2;
                }
            }
            return level;
        }
    }

    public static class VehicleOtherTypeCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleOtherTypeCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            String vehicleType = details.vehicleType();
            int level = 0;
            if (vehicleType != null && !vehicleType.isEmpty()) {
                if ("Other".equalsIgnoreCase(vehicleType)) {
                    level = 2;
                }
            }
            return level;
        }
    }

    public static class VehicleClassificationCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleClassificationCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            String classification = details.vehicleClassification();
            int level = 0;
            if ("ACO".equalsIgnoreCase(classification) ) {
                level = 2;
            }

            return level;
        }
    }

    public static class VehicleDriveWayStorageCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleDriveWayStorageCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            List<String> storages = details.vehicleStorage().vehicleStorage();
            int level = 0;
            if (storages != null && !storages.isEmpty()) {
                for (String storage : storages) {
                    if (storage.equals("Driveway / Carport")) {
                        level = 2;
                        break;
                    }
                }
            }
            return level;
        }
    }

    public static class VehicleStreetStorageCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleStreetStorageCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            List<String> storages = details.vehicleStorage().vehicleStorage();
            int level = 0;
            if (storages != null && !storages.isEmpty()) {
                for (String storage : storages) {
                    if (storage.equals("Street")) {
                        level = 4;
                        break;
                    }
                }
            }
            return level;
        }
    }

    public static class VehicleOtherStorageCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleOtherStorageCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            List<String> storages = details.vehicleStorage().vehicleStorage();
            int level = 0;
            if (storages != null && !storages.isEmpty()) {
                for (String storage : storages) {
                    if (storage.equals("Other - Please Specify")) {
                        level = 4;
                        return level;
                    }
                }
            }
            return level;
        }
    }

    public static class VehicleNotGarageStorageCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleNotGarageStorageCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            List<String> storages = details.vehicleStorage().vehicleStorage();

            if (storages != null && !storages.isEmpty()) {
                for (String storage : storages) {
                    if (!storage.equals("Locked Garage")) {
                        return  4;
                    }
                }
            }
            return 0;
        }
    }

    public static class BusinessUseCartageCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public BusinessUseCartageCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            List<String> uses = details.vehicleBusinessUseDetails();

            if (uses != null && !uses.isEmpty()) {
                for (String use : uses) {
                    if (use.equals("Cartage of Business Stock / Tools of Trade")) {
                        return  3;
                    }
                }
            }
            return 0;

        }
    }

    public static class BusinessUseOtherCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public BusinessUseOtherCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            List<String> uses = details.vehicleBusinessUseDetails();
            if (uses != null && !uses.isEmpty()) {
                for (String use : uses) {
                    if (use.equals("Other - Please Specify")) {
                        return 3;
                    }
                }
            }
            return 0;

        }
    }

    public static class VehicleModificationCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleModificationCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            VehicleModificationDetails modDetails = details.vehicleModificationDetails();
            if (modDetails != null) {
                String vehicleModOther = modDetails.vechicleModificationsOtherDetails();
                if (vehicleModOther != null && !vehicleModOther.isEmpty()) {
                    return 2;
                }
            }
            return 0;
        }

    }

    public static class VehicleStolenCondition implements UnderwritingCondition {
        private final VehicleDetails details;

        public VehicleStolenCondition(VehicleDetails details) {
            this.details = details;
        }

        @Override
        public int getAuthorityLevel() {
            if (details.vehicleReportedStolenFlag() != null &&
                    details.vehicleReportedStolenFlag()
            ) {
                return 3;
            }
            return 0;
        }
    }

    public static class SumInsuredCondition implements UnderwritingCondition {
        private final BigDecimal totalSumInsured;
        private final ProductType productType;

        public SumInsuredCondition(BigDecimal totalSumInsured, ProductType productType) {
            this.totalSumInsured = totalSumInsured;
            this.productType = productType;
        }

        @Override
        public int getAuthorityLevel() {
            BigDecimal[] limit = Limit.get(productType);
            if (totalSumInsured != null) {
                if (totalSumInsured.compareTo(limit[1]) <= 0) {
                    return 1;
                }
                if (totalSumInsured.compareTo(limit[2]) <= 0) {
                    return 2;
                }

                if (totalSumInsured.compareTo(limit[3]) <= 0) {
                    return 3;
                }

                if (totalSumInsured.compareTo(limit[4]) <= 0 ) {
                    return 4;
                }
                if (totalSumInsured.compareTo(limit[4]) > 0  ) {
                    return 4;
                }

            }
            return 0;
        }

        private static class Limit {
            private static final Map<ProductType, BigDecimal[]> limitsMap = Map.of(
                    ProductType.PRESTIGE, new BigDecimal[]{
                            new BigDecimal("0"),
                            new BigDecimal("100000"),
                            new BigDecimal("250000"),
                            new BigDecimal("350000"),
                            new BigDecimal("575000")
                    },
                    ProductType.CLASSIC, new BigDecimal[]{
                            new BigDecimal("0"),
                            new BigDecimal("50000"),
                            new BigDecimal("150000"),
                            new BigDecimal("350000"),
                            new BigDecimal("575000")
                    },
                    ProductType.MOTORCYCLE, new BigDecimal[]{
                            new BigDecimal("0"),
                            new BigDecimal("20000"),
                            new BigDecimal("50000"),  // Levels 1 and 2 have the same amount for Motorcycle
                            new BigDecimal("75000"),
                            new BigDecimal("172500")
                    }
            );

            public static BigDecimal[] get(ProductType productType) {
                return limitsMap.get(productType);
            }
        }
    }

    public static class TotalSumInsuredCondition implements UnderwritingCondition {
        private final BigDecimal totalSumInsured;
        private final List<Element> vehicleList;
        int level = 0;

        public TotalSumInsuredCondition(BigDecimal totalSumInsured, List<Element> vehicleList ) {
            this.totalSumInsured = totalSumInsured;
            this.vehicleList = vehicleList;

        }

        @Override
        public int getAuthorityLevel() {
            BigDecimal[] limit = new BigDecimal[] {
                    new BigDecimal("0"),
                    new BigDecimal("1000000"),
                    new BigDecimal("2000000"),
                    new BigDecimal("3000000"),
                    new BigDecimal("5750000")
            };

            if(vehicleList != null && vehicleList.size() >1){
                if (totalSumInsured != null) {
                    if (totalSumInsured.compareTo(limit[1]) <= 0) {
                        level = 1;
                    } else if (totalSumInsured.compareTo(limit[1]) > 0 && totalSumInsured.compareTo(limit[2]) <= 0) {
                        level = 2;
                    } else if (totalSumInsured.compareTo(limit[2]) > 0 && totalSumInsured.compareTo(limit[3]) <= 0) {
                        level = 3;
                    } else if (totalSumInsured.compareTo(limit[3]) > 0 && totalSumInsured.compareTo(limit[4]) <= 0) {
                        level = 4;
                    } else if ( totalSumInsured.compareTo(limit[4]) > 0) {
                        level = 4;
                    }
                }
            }
            logger.info("TOTAL FLEET LEVEL: " + level);
            return level;
        }
    }

    public static class DriverDetailCondition implements UnderwritingCondition {
        private final List<NamedDriverDetails> drivers;

        public DriverDetailCondition(List<NamedDriverDetails> drivers) {
            this.drivers = drivers;
        }

        @Override
        public int getAuthorityLevel() {
            int level = 0;

            NamedDriverDetails mainDriver = null;
            if (drivers != null && !drivers.isEmpty()) {
                for (NamedDriverDetails driver : drivers) {
                    if (driver.vehicleDriverMainFlag() != null) {
                        if (driver.vehicleDriverMainFlag()) {
                            if (mainDriver != null) {
                                throw new IllegalArgumentException("Multiple main drivers found");
                            }
                            mainDriver = driver;
                        }
                    }
                }
                if (mainDriver != null && mainDriver.vehicleDriverAge() < 25) {
                    level = 4;
                }
            }
            return level;
        }
    }

    public static class NamedDriverUnderTwentyFive implements UnderwritingCondition {
        private final List<NamedDriverDetails> drivers;

        public NamedDriverUnderTwentyFive(List<NamedDriverDetails> drivers) {
            this.drivers = drivers;
        }

        @Override
        public int getAuthorityLevel() {
            int level = 0;

            NamedDriverDetails mainDriver = null;
            if (drivers != null && !drivers.isEmpty()) {
                // Check other drivers
                for (NamedDriverDetails driver : drivers) {
                    if (driver.vehicleDriverLicenceYear() != null) {
                        if ( driver.vehicleDriverAge() < 25 && !driver.vehicleDriverMainFlag()) {
                            level = Math.max(level, 2);
                        }
                    }
                }
            }
            return level;
        }
    }

    public static class NamedDriverLicenseAndYearCondition implements UnderwritingCondition {
        private final List<NamedDriverDetails> drivers;

        public NamedDriverLicenseAndYearCondition(List<NamedDriverDetails> drivers) {
            this.drivers = drivers;
        }

        @Override
        public int getAuthorityLevel() {
            int currentYear = Year.now().getValue();
            int level = 0;

            NamedDriverDetails mainDriver = null;
            if (drivers != null && !drivers.isEmpty()) {
                // Check other drivers
                for (NamedDriverDetails driver : drivers) {
                    if (driver.vehicleDriverLicenceYear() != null) {
                        int licenceYears = currentYear - driver.vehicleDriverLicenceYear();
                        if (licenceYears <= 2 && hasFullLicence(driver.vehicleDriverLicenceType())) {
                            level = Math.max(level, 2);
                        }
                    }
                }
            }
            return level;
        }
    }

    public static class NamedDriverLicenceNotFull implements UnderwritingCondition {
        private final List<NamedDriverDetails> drivers;

        public NamedDriverLicenceNotFull(List<NamedDriverDetails> drivers) {
            this.drivers = drivers;
        }

        @Override
        public int getAuthorityLevel() {
            int currentYear = Year.now().getValue();
            int level = 0;

            NamedDriverDetails mainDriver = null;
            if (drivers != null && !drivers.isEmpty()) {
                // Check other drivers
                for (NamedDriverDetails driver : drivers) {
                    for (String licence : driver.vehicleDriverLicenceType()){
                        if(!"Full".equalsIgnoreCase(licence)){
                            level = 2;
                        }
                    }
                }
            }
            return level;
        }
    }


    public static class TargaCondition implements UnderwritingCondition {
        private final List<Element> vehicleExposureElements;
        private List<String> levelFourExtensions = new ArrayList<>(
                Arrays.asList(
                        "OptionalTargaTour",
                        "OptionalTargaTourPolicy"
                )
        );

        public TargaCondition(Collection<Element> elements) {
            this.vehicleExposureElements = new ArrayList<>(elements);
        }

        @Override
        public int getAuthorityLevel() {
            int level = 0;

            for (Element mainCoverageElement : vehicleExposureElements) {
                if (mainCoverageElement.elements() != null && !mainCoverageElement.elements().isEmpty()) {
                    List<Element> extensions = new ArrayList<>(mainCoverageElement.elements());
                    for (Element extension : extensions) {
                        if (levelFourExtensions.contains(extension.type())) {
                            logger.info("LEVEL 4 EXTENSION DETECTED = " + extension.type());
                            level = 4;
                        }
                    }
                }
            }
            return level;
        }
    }


    public static class TrackCondition implements UnderwritingCondition {
        private final List<Element> vehicleExposureElements;
        private List<String> levelFourExtensions = new ArrayList<>(
                Arrays.asList(
                        "OptionalTrackDayQuote",
                        "OptionalTrackDayPolicy"
                )
        );

        public TrackCondition(Collection<Element> elements) {
            this.vehicleExposureElements = new ArrayList<>(elements);
        }

        @Override
        public int getAuthorityLevel() {
            int level = 0;
            for (Element mainCoverageElement : vehicleExposureElements) {
                if (mainCoverageElement.elements() != null && !mainCoverageElement.elements().isEmpty()) {
                    List<Element> extensions = new ArrayList<>(mainCoverageElement.elements());
                    for (Element extension : extensions) {
                        if (levelFourExtensions.contains(extension.type())) {
                            logger.info("LEVEL 4 EXTENSION DETECTED = " + extension.type());
                            level = 4;
                        }
                    }
                }
            }
            return level;
        }
    }

    public static class GTMembershipCondition implements UnderwritingCondition {
        private final GTClubMembershipExposure gtExposure;

        public GTMembershipCondition(GTClubMembershipExposure gtExposure) {
            this.gtExposure = gtExposure;
        }

        @Override
        public int getAuthorityLevel() {
            int level = 0;
            logger.info("Gt Membership Data= " + gtExposure);
            if(gtExposure != null){
                level = 4;
            }

            return level;
        }
    }


    private static boolean hasFullLicence(List<String> types) {
        for (String type : types) {
            if ("Full".equalsIgnoreCase(type)) {
                return true;
            }
        }
        return false;
    }

    public static class LicenceDisclosureCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public LicenceDisclosureCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyLostLicenceDisclosureDetails() != null && !disclosureDetails.policyLostLicenceDisclosureDetails().isEmpty()
                        && disclosureDetails.policyDisclosureLostLicence() != null && disclosureDetails.policyDisclosureLostLicence()) {
                    for (LicenceLostDisclosureDetails details : disclosureDetails.policyLostLicenceDisclosureDetails()) {

                        int suspensionPeriodYear = Period.between(details.policyDisclosureLostLicenceDate(), currentDate).getYears();
                        if (suspensionPeriodYear >= 5 && suspensionPeriodYear <= 7) {
                            level = Math.max(level, 3);
                        } else if(suspensionPeriodYear < 5) {
                            level = 4;
                        }
                    }
                }
            }

            return level;
        }
    }

    public static class LicenseLossMoreThanTwelve implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public LicenseLossMoreThanTwelve(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyLostLicenceDisclosureDetails() != null && !disclosureDetails.policyLostLicenceDisclosureDetails().isEmpty()
                        && disclosureDetails.policyDisclosureLostLicence() != null && disclosureDetails.policyDisclosureLostLicence()) {
                    for (LicenceLostDisclosureDetails details : disclosureDetails.policyLostLicenceDisclosureDetails()) {
                        for (String suspensionPeriod : details.policyDisclosureLostLicenceSuspensionPeriod()) {
                            if ("12 Months".equalsIgnoreCase(suspensionPeriod) || "Indefinite".equalsIgnoreCase(suspensionPeriod) || "Other - Please specify".equalsIgnoreCase(suspensionPeriod)) {
                                level = 4;
                                break;
                            }
                        }
                    }
                }
            }

            return level;
        }
    }

    public static class ConvictionOverSevenDisclosureCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public ConvictionOverSevenDisclosureCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosureCriminalConviction() != null && disclosureDetails.policyDisclosureCriminalConviction()
                        && disclosureDetails.policyCriminalConviectionDisclosureDetails() != null && !disclosureDetails.policyCriminalConviectionDisclosureDetails().isEmpty()) {
                    for (CriminalConvictionDisclosureDetails details : disclosureDetails.policyCriminalConviectionDisclosureDetails()) {
                        int convictionPeriodYear = Period.between(details.policyDisclosureCriminalConvictionDate(), currentDate).getYears();
                        if (convictionPeriodYear > 7) {
                            return 3;
                        }
                    }
                }
            }
            return 0;
        }
    }

    public static class ConvictionWithinSevenDisclosureCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public ConvictionWithinSevenDisclosureCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosureCriminalConviction() != null && disclosureDetails.policyDisclosureCriminalConviction()
                        && disclosureDetails.policyCriminalConviectionDisclosureDetails() != null && !disclosureDetails.policyCriminalConviectionDisclosureDetails().isEmpty()) {
                    for (CriminalConvictionDisclosureDetails details : disclosureDetails.policyCriminalConviectionDisclosureDetails()) {
                        int convictionPeriodYear = Period.between(details.policyDisclosureCriminalConvictionDate(), currentDate).getYears();
                        if (convictionPeriodYear <= 7) {
                            return 4;
                        }
                    }
                }
            }
            return 0;
        }
    }

    public static class InsuranceCancelledDeclinedCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public InsuranceCancelledDeclinedCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosureInsuranceHistory() != null &&
                        disclosureDetails.policyDisclosureInsuranceHistory()
                ) {
                    level = 4;
                }
            }
            return level;
        }
    }

    public static class PendingProsecutionCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public PendingProsecutionCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosurePendingProsecution() != null &&
                        disclosureDetails.policyDisclosurePendingProsecution()
                ) {
                    level = 4;
                }
            }
            return level;
        }
    }

    public static class BankruptcyCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public BankruptcyCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosureBankruptcy() != null &&
                        disclosureDetails.policyDisclosureBankruptcy()
                ) {
                    level = 4;
                }
            }
            return level;
        }
    }

    public static class ClaimDeclinedCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public ClaimDeclinedCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosureDeclinedClaim() != null &&
                        disclosureDetails.policyDisclosureDeclinedClaim()
                ) {
                    level = 4;
                }
            }
            return level;
        }
    }

    public static class AccidentsDisclosureCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public AccidentsDisclosureCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosureClaimsFlag() != null && disclosureDetails.policyDisclosureClaimsFlag()
                        && disclosureDetails.claimsDisclosureDetails() != null && !disclosureDetails.claimsDisclosureDetails().isEmpty()) {
                    for (PolicyClaimsDisclosureDetails details : disclosureDetails.claimsDisclosureDetails()) {
                        int accidentPeriodMonths = Period.between(details.policyDisclosureClaimDate(), currentDate).getMonths();
                        int accidentPeriodYears = Period.between(details.policyDisclosureClaimDate(), currentDate).getYears();

                        if (disclosureDetails.claimsDisclosureDetails().size() == 1) {
                            for (String cost : details.policyDisclosureClaimCost()) {
                                if ("$5,750 - $11,500".equalsIgnoreCase(cost) || "Under $5,750".equalsIgnoreCase(cost)) {
                                    level = Math.max(level, 1);
                                }
                                if ("$11,500 - $28,750".equalsIgnoreCase(cost)) {
                                    level = Math.max(level, 2);
                                }
                            }
                        }
                        if (accidentPeriodYears < 5) {
                            for (String cost : details.policyDisclosureClaimCost()) {
                                if ("Over $57,500".equalsIgnoreCase(cost)) {
                                    level = 4;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            return level;
        }
    }

    public static class PriorClaimWithLastTweleve implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public PriorClaimWithLastTweleve(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosureClaimsFlag() != null && disclosureDetails.policyDisclosureClaimsFlag()
                        && disclosureDetails.claimsDisclosureDetails() != null && !disclosureDetails.claimsDisclosureDetails().isEmpty()) {
                    for (PolicyClaimsDisclosureDetails details : disclosureDetails.claimsDisclosureDetails()) {
                        int accidentPeriodMonths = Period.between(details.policyDisclosureClaimDate(), currentDate).getMonths();
                        if(accidentPeriodMonths < 12){
                            for (String cost : details.policyDisclosureClaimCost()) {
                                if("$28,750 - $57,500".equalsIgnoreCase(cost) ||"Over $57,500".equalsIgnoreCase(cost) ){
                                    level = 4;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            return level;
        }
    }

    public static class AccidentsTwoOrMoreDisclosureCondition implements UnderwritingCondition {
        private final PolicyDisclosureDetails disclosureDetails;

        public AccidentsTwoOrMoreDisclosureCondition(PolicyDisclosureDetails disclosureDetails) {
            this.disclosureDetails = disclosureDetails;
        }

        @Override
        public int getAuthorityLevel() {
            LocalDate currentDate = LocalDate.now();
            int level = 0;

            if (disclosureDetails != null) {
                if (disclosureDetails.policyDisclosureClaimsFlag() != null && disclosureDetails.policyDisclosureClaimsFlag()
                        && disclosureDetails.claimsDisclosureDetails() != null && !disclosureDetails.claimsDisclosureDetails().isEmpty()) {
                    for (PolicyClaimsDisclosureDetails details : disclosureDetails.claimsDisclosureDetails()) {
                        int accidentPeriodMonths = Period.between(details.policyDisclosureClaimDate(), currentDate).getMonths();

                        if (disclosureDetails.claimsDisclosureDetails().size() > 1 && accidentPeriodMonths < 12) {
                            for (String cause : details.policyDisclosureCauseOfLoss()) {
                                if (!"Window/Glass".equalsIgnoreCase(cause)) {
                                    level = 4;
                                    break;
                                }
                            }
                        }
                    }
                }
            }
            return level;
        }
    }

    public static class Evaluator {
        private final List<UnderwritingCondition> conditions = new ArrayList<>();

        public void addCondition(UnderwritingCondition condition) {
            conditions.add(condition);
        }

        public int evaluateConditions() {
            int maxLevel = 0;

            for (UnderwritingCondition condition : conditions) {
                int level = condition.getAuthorityLevel();
                if (level > maxLevel) {
                    maxLevel = level;
                }
            }

            return maxLevel;
        }
    }

    public static String evaluateAuthorityLevel(Object quote, BigDecimal totalSumInsured, List<Element> element) {
        if (quote instanceof ClassicCoverQuote) {
            return evaluateClassicCover((ClassicCoverQuote) quote, totalSumInsured, element);
        } else if (quote instanceof MotorcycleCoverQuote) {
            return evaluateMotorcycleCover((MotorcycleCoverQuote) quote, totalSumInsured, element);
        } else if (quote instanceof PrestigeCoverQuote) {
            return evaluatePrestigeCover((PrestigeCoverQuote) quote, totalSumInsured, element);
        } else if(quote instanceof ClassicCoverSegment){
            return evaluateClassicCoverSegment((ClassicCoverSegment) quote, totalSumInsured, element);
        } else if(quote instanceof PrestigeCoverSegment){
            return evaluatePrestigeCoverSegment((PrestigeCoverSegment) quote, totalSumInsured, element);
        } else if(quote instanceof MotorcycleCoverSegment){
            return evaluateMotorcycleCoverSegment((MotorcycleCoverSegment) quote, totalSumInsured, element);
        }
        return "Admin";
    }

    public static String evaluateClassicCover(ClassicCoverQuote quote, BigDecimal totalSumInsured, List<Element> element) {
        UnderwritingRulesUtils.Evaluator evaluator = new UnderwritingRulesUtils.Evaluator();
        quote.classicVehicleExposures().forEach(vehicleExposure -> {
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();

                if (details != null) {
                    UnderwritingRulesUtils.VehicleKartTypeCondition vehicleKartTypeCondition =
                            new UnderwritingRulesUtils.VehicleKartTypeCondition(details);
                    UnderwritingRulesUtils.VehicleOtherTypeCondition vehicleOtherTypeCondition =
                            new UnderwritingRulesUtils.VehicleOtherTypeCondition(details);
                    UnderwritingRulesUtils.VehicleClassificationCondition vehicleClassCondition =
                            new UnderwritingRulesUtils.VehicleClassificationCondition(details);
                    UnderwritingRulesUtils.VehicleDriveWayStorageCondition vehicleDriveWayStorageCondition =
                            new UnderwritingRulesUtils.VehicleDriveWayStorageCondition(details);
                    UnderwritingRulesUtils.VehicleStreetStorageCondition vehicleStreetStorageCondition =
                            new UnderwritingRulesUtils.VehicleStreetStorageCondition(details);
                    UnderwritingRulesUtils.VehicleOtherStorageCondition vehicleOtherStorageCondition =
                            new UnderwritingRulesUtils.VehicleOtherStorageCondition(details);
                    UnderwritingRulesUtils.BusinessUseCartageCondition businessUseCartageCondition =
                            new UnderwritingRulesUtils.BusinessUseCartageCondition(details);
                    UnderwritingRulesUtils.BusinessUseOtherCondition businessUseOtherCondition =
                            new UnderwritingRulesUtils.BusinessUseOtherCondition(details);
                    UnderwritingRulesUtils.VehicleModificationCondition vehicleModOtherCondition =
                            new UnderwritingRulesUtils.VehicleModificationCondition(details);
                    UnderwritingRulesUtils.VehicleStolenCondition vehicleStolenCondition =
                            new UnderwritingRulesUtils.VehicleStolenCondition(details);

                    evaluator.addCondition(vehicleKartTypeCondition);
                    evaluator.addCondition(vehicleOtherTypeCondition);
                    evaluator.addCondition(vehicleClassCondition);
                    evaluator.addCondition(vehicleDriveWayStorageCondition);
                    evaluator.addCondition(vehicleStreetStorageCondition);
                    evaluator.addCondition(vehicleOtherStorageCondition);
                    evaluator.addCondition(businessUseCartageCondition);
                    evaluator.addCondition(businessUseOtherCondition);
                    evaluator.addCondition(vehicleModOtherCondition);
                    evaluator.addCondition(vehicleStolenCondition);

                    List<NamedDriverDetails> drivers = vehicleExposure.data().vehicleDetails().namedDriverDetails();
                    if (drivers != null && !drivers.isEmpty()) {
                        UnderwritingRulesUtils.DriverDetailCondition driverDetailCondition =
                                new UnderwritingRulesUtils.DriverDetailCondition(drivers);
                        evaluator.addCondition(driverDetailCondition);
                        UnderwritingRulesUtils.NamedDriverUnderTwentyFive namedDriverUnderTwentyFive =
                                new UnderwritingRulesUtils.NamedDriverUnderTwentyFive(drivers);
                        evaluator.addCondition(namedDriverUnderTwentyFive);
                        UnderwritingRulesUtils.NamedDriverLicenceNotFull namedDriverLicenceNotFull =
                                new UnderwritingRulesUtils.NamedDriverLicenceNotFull(drivers);
                        evaluator.addCondition(namedDriverLicenceNotFull);
                        UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition driverLicenseAndYearCondition =
                                new UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition(drivers);
                        evaluator.addCondition(driverLicenseAndYearCondition);
                    }


                }
            }
        });

        UnderwritingRulesUtils.SumInsuredCondition sumInsuredCondition =
                new UnderwritingRulesUtils.SumInsuredCondition(totalSumInsured, UnderwritingRulesUtils.ProductType.CLASSIC);
        UnderwritingRulesUtils.TotalSumInsuredCondition totalSumInsuredCondition =
                new UnderwritingRulesUtils.TotalSumInsuredCondition(totalSumInsured, element);
        UnderwritingRulesUtils.LicenceDisclosureCondition licenceCondition =
                new UnderwritingRulesUtils.LicenceDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.LicenseLossMoreThanTwelve licenseLossMoreThanTwelve =
                new UnderwritingRulesUtils.LicenseLossMoreThanTwelve(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition convictionOverSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition convictionWithinSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition insuranceCancelledDeclinedCondition =
                new UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PendingProsecutionCondition pendingProsecutionCondition =
                new UnderwritingRulesUtils.PendingProsecutionCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.BankruptcyCondition bankruptcyCondition =
                new UnderwritingRulesUtils.BankruptcyCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ClaimDeclinedCondition claimDeclinedCondition =
                new UnderwritingRulesUtils.ClaimDeclinedCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsDisclosureCondition accidentsCondition =
                new UnderwritingRulesUtils.AccidentsDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition accidentsTwoOrMoreDisclosureCondition =
                new UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PriorClaimWithLastTweleve priorClaimWithLastTweleve =
                new UnderwritingRulesUtils.PriorClaimWithLastTweleve(quote.data().policyDisclosureDetails());

        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(totalSumInsuredCondition);
        evaluator.addCondition(licenceCondition);
        evaluator.addCondition(licenseLossMoreThanTwelve);
        evaluator.addCondition(convictionOverSevenDisclosureCondition);
        evaluator.addCondition(convictionWithinSevenDisclosureCondition);
        evaluator.addCondition(insuranceCancelledDeclinedCondition);
        evaluator.addCondition(pendingProsecutionCondition);
        evaluator.addCondition(bankruptcyCondition);
        evaluator.addCondition(claimDeclinedCondition);
        evaluator.addCondition(accidentsCondition);
        evaluator.addCondition(accidentsTwoOrMoreDisclosureCondition);
        evaluator.addCondition(priorClaimWithLastTweleve);

        return getRequiredLevel(evaluator.evaluateConditions());
    }

    public static String evaluateMotorcycleCover(MotorcycleCoverQuote quote, BigDecimal totalSumInsured, List<Element> element) {
        UnderwritingRulesUtils.Evaluator evaluator = new UnderwritingRulesUtils.Evaluator();

        quote.motorcycleVehicleExposures().forEach(vehicleExposure -> {
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();

                if (details != null) {
                    UnderwritingRulesUtils.VehicleKartTypeCondition vehicleKartTypeCondition =
                            new UnderwritingRulesUtils.VehicleKartTypeCondition(details);
                    UnderwritingRulesUtils.VehicleOtherTypeCondition vehicleOtherTypeCondition =
                            new UnderwritingRulesUtils.VehicleOtherTypeCondition(details);
                    UnderwritingRulesUtils.VehicleClassificationCondition vehicleClassCondition =
                            new UnderwritingRulesUtils.VehicleClassificationCondition(details);
                    UnderwritingRulesUtils.VehicleNotGarageStorageCondition vehicleNotGarageStorageCondition =
                            new UnderwritingRulesUtils.VehicleNotGarageStorageCondition(details);
                    UnderwritingRulesUtils.BusinessUseCartageCondition businessUseCartageCondition =
                            new UnderwritingRulesUtils.BusinessUseCartageCondition(details);
                    UnderwritingRulesUtils.BusinessUseOtherCondition businessUseOtherCondition =
                            new UnderwritingRulesUtils.BusinessUseOtherCondition(details);
                    UnderwritingRulesUtils.VehicleModificationCondition vehicleModOtherCondition =
                            new UnderwritingRulesUtils.VehicleModificationCondition(details);
                    UnderwritingRulesUtils.VehicleStolenCondition vehicleStolenCondition =
                            new UnderwritingRulesUtils.VehicleStolenCondition(details);
                    evaluator.addCondition(vehicleKartTypeCondition);
                    evaluator.addCondition(vehicleOtherTypeCondition);
                    evaluator.addCondition(vehicleClassCondition);
                    evaluator.addCondition(vehicleNotGarageStorageCondition);
                    evaluator.addCondition(businessUseCartageCondition);
                    evaluator.addCondition(businessUseOtherCondition);
                    evaluator.addCondition(vehicleModOtherCondition);
                    evaluator.addCondition(vehicleStolenCondition);

                    List<NamedDriverDetails> drivers = vehicleExposure.data().vehicleDetails().namedDriverDetails();
                    if (drivers != null && !drivers.isEmpty()) {
                        UnderwritingRulesUtils.DriverDetailCondition driverDetailCondition =
                                new UnderwritingRulesUtils.DriverDetailCondition(drivers);
                        evaluator.addCondition(driverDetailCondition);
                        UnderwritingRulesUtils.NamedDriverUnderTwentyFive namedDriverUnderTwentyFive =
                                new UnderwritingRulesUtils.NamedDriverUnderTwentyFive(drivers);
                        evaluator.addCondition(namedDriverUnderTwentyFive);
                        UnderwritingRulesUtils.NamedDriverLicenceNotFull namedDriverLicenceNotFull =
                                new UnderwritingRulesUtils.NamedDriverLicenceNotFull(drivers);
                        evaluator.addCondition(namedDriverLicenceNotFull);
                        UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition driverLicenseAndYearCondition =
                                new UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition(drivers);
                        evaluator.addCondition(driverLicenseAndYearCondition);
                    }
                }
            }
        });

        UnderwritingRulesUtils.SumInsuredCondition sumInsuredCondition =
                new UnderwritingRulesUtils.SumInsuredCondition(totalSumInsured, UnderwritingRulesUtils.ProductType.MOTORCYCLE);
        UnderwritingRulesUtils.TotalSumInsuredCondition totalSumInsuredCondition =
                new UnderwritingRulesUtils.TotalSumInsuredCondition(totalSumInsured, element);
        UnderwritingRulesUtils.LicenceDisclosureCondition licenceCondition =
                new UnderwritingRulesUtils.LicenceDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.LicenseLossMoreThanTwelve licenseLossMoreThanTwelve =
                new UnderwritingRulesUtils.LicenseLossMoreThanTwelve(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition convictionOverSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition convictionWithinSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition insuranceCancelledDeclinedCondition =
                new UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PendingProsecutionCondition pendingProsecutionCondition =
                new UnderwritingRulesUtils.PendingProsecutionCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.BankruptcyCondition bankruptcyCondition =
                new UnderwritingRulesUtils.BankruptcyCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ClaimDeclinedCondition claimDeclinedCondition =
                new UnderwritingRulesUtils.ClaimDeclinedCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsDisclosureCondition accidentsCondition =
                new UnderwritingRulesUtils.AccidentsDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition accidentsTwoOrMoreDisclosureCondition =
                new UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PriorClaimWithLastTweleve priorClaimWithLastTweleve =
                new UnderwritingRulesUtils.PriorClaimWithLastTweleve(quote.data().policyDisclosureDetails());


        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(totalSumInsuredCondition);
        evaluator.addCondition(licenceCondition);
        evaluator.addCondition(licenseLossMoreThanTwelve);
        evaluator.addCondition(convictionOverSevenDisclosureCondition);
        evaluator.addCondition(convictionWithinSevenDisclosureCondition);
        evaluator.addCondition(insuranceCancelledDeclinedCondition);
        evaluator.addCondition(pendingProsecutionCondition);
        evaluator.addCondition(bankruptcyCondition);
        evaluator.addCondition(claimDeclinedCondition);
        evaluator.addCondition(accidentsCondition);
        evaluator.addCondition(accidentsTwoOrMoreDisclosureCondition);
        evaluator.addCondition(priorClaimWithLastTweleve);

        return getRequiredLevel(evaluator.evaluateConditions());
    }

    public static String evaluatePrestigeCover(PrestigeCoverQuote quote, BigDecimal totalSumInsured, List<Element> element) {
        UnderwritingRulesUtils.Evaluator evaluator = new UnderwritingRulesUtils.Evaluator();

        quote.prestigeVehicleExposures().forEach(vehicleExposure -> {
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();

                if (details != null) {
                    UnderwritingRulesUtils.VehicleKartTypeCondition vehicleKartTypeCondition =
                            new UnderwritingRulesUtils.VehicleKartTypeCondition(details);
                    UnderwritingRulesUtils.VehicleOtherTypeCondition vehicleOtherTypeCondition =
                            new UnderwritingRulesUtils.VehicleOtherTypeCondition(details);
                    UnderwritingRulesUtils.VehicleClassificationCondition vehicleClassCondition =
                            new UnderwritingRulesUtils.VehicleClassificationCondition(details);
                    UnderwritingRulesUtils.VehicleDriveWayStorageCondition vehicleDriveWayStorageCondition =
                            new UnderwritingRulesUtils.VehicleDriveWayStorageCondition(details);
                    UnderwritingRulesUtils.VehicleStreetStorageCondition vehicleStreetStorageCondition =
                            new UnderwritingRulesUtils.VehicleStreetStorageCondition(details);
                    UnderwritingRulesUtils.VehicleOtherStorageCondition vehicleOtherStorageCondition =
                            new UnderwritingRulesUtils.VehicleOtherStorageCondition(details);
                    UnderwritingRulesUtils.BusinessUseCartageCondition businessUseCartageCondition =
                            new UnderwritingRulesUtils.BusinessUseCartageCondition(details);
                    UnderwritingRulesUtils.BusinessUseOtherCondition businessUseOtherCondition =
                            new UnderwritingRulesUtils.BusinessUseOtherCondition(details);
                    UnderwritingRulesUtils.VehicleModificationCondition vehicleModOtherCondition =
                            new UnderwritingRulesUtils.VehicleModificationCondition(details);
                    UnderwritingRulesUtils.VehicleStolenCondition vehicleStolenCondition =
                            new UnderwritingRulesUtils.VehicleStolenCondition(details);
                    evaluator.addCondition(vehicleKartTypeCondition);
                    evaluator.addCondition(vehicleOtherTypeCondition);
                    evaluator.addCondition(vehicleClassCondition);
                    evaluator.addCondition(vehicleDriveWayStorageCondition);
                    evaluator.addCondition(vehicleStreetStorageCondition);
                    evaluator.addCondition(vehicleOtherStorageCondition);
                    evaluator.addCondition(businessUseCartageCondition);
                    evaluator.addCondition(businessUseOtherCondition);
                    evaluator.addCondition(vehicleModOtherCondition);
                    evaluator.addCondition(vehicleStolenCondition);

                    List<NamedDriverDetails> drivers = vehicleExposure.data().vehicleDetails().namedDriverDetails();
                    if (drivers != null && !drivers.isEmpty()) {
                        UnderwritingRulesUtils.DriverDetailCondition driverDetailCondition =
                                new UnderwritingRulesUtils.DriverDetailCondition(drivers);
                        evaluator.addCondition(driverDetailCondition);
                        UnderwritingRulesUtils.NamedDriverUnderTwentyFive namedDriverUnderTwentyFive =
                                new UnderwritingRulesUtils.NamedDriverUnderTwentyFive(drivers);
                        evaluator.addCondition(namedDriverUnderTwentyFive);
                        UnderwritingRulesUtils.NamedDriverLicenceNotFull namedDriverLicenceNotFull =
                                new UnderwritingRulesUtils.NamedDriverLicenceNotFull(drivers);
                        evaluator.addCondition(namedDriverLicenceNotFull);
                        UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition driverLicenseAndYearCondition =
                                new UnderwritingRulesUtils.NamedDriverLicenseAndYearCondition(drivers);
                        evaluator.addCondition(driverLicenseAndYearCondition);
                    }
                }
            }
        });

        UnderwritingRulesUtils.SumInsuredCondition sumInsuredCondition =
                new UnderwritingRulesUtils.SumInsuredCondition(totalSumInsured, UnderwritingRulesUtils.ProductType.PRESTIGE);
        UnderwritingRulesUtils.TotalSumInsuredCondition totalSumInsuredCondition =
                new UnderwritingRulesUtils.TotalSumInsuredCondition(totalSumInsured, element);
        UnderwritingRulesUtils.LicenceDisclosureCondition licenceCondition =
                new UnderwritingRulesUtils.LicenceDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.LicenseLossMoreThanTwelve licenseLossMoreThanTwelve =
                new UnderwritingRulesUtils.LicenseLossMoreThanTwelve(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition convictionOverSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition convictionWithinSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition insuranceCancelledDeclinedCondition =
                new UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PendingProsecutionCondition pendingProsecutionCondition =
                new UnderwritingRulesUtils.PendingProsecutionCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.BankruptcyCondition bankruptcyCondition =
                new UnderwritingRulesUtils.BankruptcyCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ClaimDeclinedCondition claimDeclinedCondition =
                new UnderwritingRulesUtils.ClaimDeclinedCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsDisclosureCondition accidentsCondition =
                new UnderwritingRulesUtils.AccidentsDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition accidentsTwoOrMoreDisclosureCondition =
                new UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition(quote.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PriorClaimWithLastTweleve priorClaimWithLastTweleve =
                new UnderwritingRulesUtils.PriorClaimWithLastTweleve(quote.data().policyDisclosureDetails());


        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(totalSumInsuredCondition);
        evaluator.addCondition(licenceCondition);
        evaluator.addCondition(licenseLossMoreThanTwelve);
        evaluator.addCondition(convictionOverSevenDisclosureCondition);
        evaluator.addCondition(convictionWithinSevenDisclosureCondition);
        evaluator.addCondition(insuranceCancelledDeclinedCondition);
        evaluator.addCondition(pendingProsecutionCondition);
        evaluator.addCondition(bankruptcyCondition);
        evaluator.addCondition(claimDeclinedCondition);
        evaluator.addCondition(accidentsCondition);
        evaluator.addCondition(accidentsTwoOrMoreDisclosureCondition);
        evaluator.addCondition(priorClaimWithLastTweleve);

        return getRequiredLevel(evaluator.evaluateConditions());
    }

    public static String evaluateClassicCoverSegment(ClassicCoverSegment segment, BigDecimal totalSumInsured, List<Element> element) {
        UnderwritingRulesUtils.Evaluator evaluator = new UnderwritingRulesUtils.Evaluator();

        segment.classicVehicleExposures().forEach(vehicleExposure -> {
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();

                if (details != null) {
                    UnderwritingRulesUtils.VehicleKartTypeCondition vehicleKartTypeCondition =
                            new UnderwritingRulesUtils.VehicleKartTypeCondition(details);
                    UnderwritingRulesUtils.VehicleOtherTypeCondition vehicleOtherTypeCondition =
                            new UnderwritingRulesUtils.VehicleOtherTypeCondition(details);
                    UnderwritingRulesUtils.VehicleClassificationCondition vehicleClassCondition =
                            new UnderwritingRulesUtils.VehicleClassificationCondition(details);
                    UnderwritingRulesUtils.VehicleDriveWayStorageCondition vehicleDriveWayStorageCondition =
                            new UnderwritingRulesUtils.VehicleDriveWayStorageCondition(details);
                    UnderwritingRulesUtils.VehicleStreetStorageCondition vehicleStreetStorageCondition =
                            new UnderwritingRulesUtils.VehicleStreetStorageCondition(details);
                    UnderwritingRulesUtils.VehicleOtherStorageCondition vehicleOtherStorageCondition =
                            new UnderwritingRulesUtils.VehicleOtherStorageCondition(details);
                    UnderwritingRulesUtils.BusinessUseCartageCondition businessUseCartageCondition =
                            new UnderwritingRulesUtils.BusinessUseCartageCondition(details);
                    UnderwritingRulesUtils.BusinessUseOtherCondition businessUseOtherCondition =
                            new UnderwritingRulesUtils.BusinessUseOtherCondition(details);
                    UnderwritingRulesUtils.VehicleModificationCondition vehicleModOtherCondition =
                            new UnderwritingRulesUtils.VehicleModificationCondition(details);
                    UnderwritingRulesUtils.VehicleStolenCondition vehicleStolenCondition =
                            new UnderwritingRulesUtils.VehicleStolenCondition(details);

                    evaluator.addCondition(vehicleKartTypeCondition);
                    evaluator.addCondition(vehicleOtherTypeCondition);
                    evaluator.addCondition(vehicleClassCondition);
                    evaluator.addCondition(vehicleDriveWayStorageCondition);
                    evaluator.addCondition(vehicleStreetStorageCondition);
                    evaluator.addCondition(vehicleOtherStorageCondition);
                    evaluator.addCondition(businessUseCartageCondition);
                    evaluator.addCondition(businessUseOtherCondition);
                    evaluator.addCondition(vehicleModOtherCondition);
                    evaluator.addCondition(vehicleStolenCondition);

                    List<NamedDriverDetails> drivers = vehicleExposure.data().vehicleDetails().namedDriverDetails();
                    if (drivers != null && !drivers.isEmpty()) {
                        UnderwritingRulesUtils.DriverDetailCondition driverDetailCondition =
                                new UnderwritingRulesUtils.DriverDetailCondition(drivers);
                        evaluator.addCondition(driverDetailCondition);
                    }
                    UnderwritingRulesUtils.TargaCondition targaCondition =
                            new UnderwritingRulesUtils.TargaCondition(vehicleExposure.element().elements());
                    evaluator.addCondition(targaCondition);
                    UnderwritingRulesUtils.TrackCondition trackCondition =
                            new UnderwritingRulesUtils.TrackCondition(vehicleExposure.element().elements());
                    evaluator.addCondition(trackCondition);
                }
            }
        });

        UnderwritingRulesUtils.SumInsuredCondition sumInsuredCondition =
                new UnderwritingRulesUtils.SumInsuredCondition(totalSumInsured, UnderwritingRulesUtils.ProductType.CLASSIC);
        UnderwritingRulesUtils.TotalSumInsuredCondition totalSumInsuredCondition =
                new UnderwritingRulesUtils.TotalSumInsuredCondition(totalSumInsured, element);
        UnderwritingRulesUtils.LicenceDisclosureCondition licenceCondition =
                new UnderwritingRulesUtils.LicenceDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.LicenseLossMoreThanTwelve licenseLossMoreThanTwelve =
                new UnderwritingRulesUtils.LicenseLossMoreThanTwelve(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition convictionOverSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition convictionWithinSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition insuranceCancelledDeclinedCondition =
                new UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PendingProsecutionCondition pendingProsecutionCondition =
                new UnderwritingRulesUtils.PendingProsecutionCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.BankruptcyCondition bankruptcyCondition =
                new UnderwritingRulesUtils.BankruptcyCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ClaimDeclinedCondition claimDeclinedCondition =
                new UnderwritingRulesUtils.ClaimDeclinedCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsDisclosureCondition accidentsCondition =
                new UnderwritingRulesUtils.AccidentsDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition accidentsTwoOrMoreDisclosureCondition =
                new UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PriorClaimWithLastTweleve priorClaimWithLastTweleve =
                new UnderwritingRulesUtils.PriorClaimWithLastTweleve(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.GTMembershipCondition gtMembershipCondition =
                new UnderwritingRulesUtils.GTMembershipCondition(segment.GTClubMembershipExposure());
        evaluator.addCondition(gtMembershipCondition);

        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(totalSumInsuredCondition);
        evaluator.addCondition(licenceCondition);
        evaluator.addCondition(licenseLossMoreThanTwelve);
        evaluator.addCondition(convictionOverSevenDisclosureCondition);
        evaluator.addCondition(convictionWithinSevenDisclosureCondition);
        evaluator.addCondition(insuranceCancelledDeclinedCondition);
        evaluator.addCondition(pendingProsecutionCondition);
        evaluator.addCondition(bankruptcyCondition);
        evaluator.addCondition(claimDeclinedCondition);
        evaluator.addCondition(accidentsCondition);
        evaluator.addCondition(accidentsTwoOrMoreDisclosureCondition);
        evaluator.addCondition(priorClaimWithLastTweleve);

        return getRequiredLevel(evaluator.evaluateConditions());
    }

    public static String evaluatePrestigeCoverSegment(PrestigeCoverSegment segment, BigDecimal totalSumInsured, List<Element> element) {
        UnderwritingRulesUtils.Evaluator evaluator = new UnderwritingRulesUtils.Evaluator();

        segment.prestigeVehicleExposures().forEach(vehicleExposure -> {
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();

                if (details != null) {
                    UnderwritingRulesUtils.VehicleKartTypeCondition vehicleKartTypeCondition =
                            new UnderwritingRulesUtils.VehicleKartTypeCondition(details);
                    UnderwritingRulesUtils.VehicleOtherTypeCondition vehicleOtherTypeCondition =
                            new UnderwritingRulesUtils.VehicleOtherTypeCondition(details);
                    UnderwritingRulesUtils.VehicleClassificationCondition vehicleClassCondition =
                            new UnderwritingRulesUtils.VehicleClassificationCondition(details);
                    UnderwritingRulesUtils.VehicleDriveWayStorageCondition vehicleDriveWayStorageCondition =
                            new UnderwritingRulesUtils.VehicleDriveWayStorageCondition(details);
                    UnderwritingRulesUtils.VehicleStreetStorageCondition vehicleStreetStorageCondition =
                            new UnderwritingRulesUtils.VehicleStreetStorageCondition(details);
                    UnderwritingRulesUtils.VehicleOtherStorageCondition vehicleOtherStorageCondition =
                            new UnderwritingRulesUtils.VehicleOtherStorageCondition(details);
                    UnderwritingRulesUtils.BusinessUseCartageCondition businessUseCartageCondition =
                            new UnderwritingRulesUtils.BusinessUseCartageCondition(details);
                    UnderwritingRulesUtils.BusinessUseOtherCondition businessUseOtherCondition =
                            new UnderwritingRulesUtils.BusinessUseOtherCondition(details);
                    UnderwritingRulesUtils.VehicleModificationCondition vehicleModOtherCondition =
                            new UnderwritingRulesUtils.VehicleModificationCondition(details);
                    UnderwritingRulesUtils.VehicleStolenCondition vehicleStolenCondition =
                            new UnderwritingRulesUtils.VehicleStolenCondition(details);

                    evaluator.addCondition(vehicleKartTypeCondition);
                    evaluator.addCondition(vehicleOtherTypeCondition);
                    evaluator.addCondition(vehicleClassCondition);
                    evaluator.addCondition(vehicleDriveWayStorageCondition);
                    evaluator.addCondition(vehicleStreetStorageCondition);
                    evaluator.addCondition(vehicleOtherStorageCondition);
                    evaluator.addCondition(businessUseCartageCondition);
                    evaluator.addCondition(businessUseOtherCondition);
                    evaluator.addCondition(vehicleModOtherCondition);
                    evaluator.addCondition(vehicleStolenCondition);

                    List<NamedDriverDetails> drivers = vehicleExposure.data().vehicleDetails().namedDriverDetails();
                    if (drivers != null && !drivers.isEmpty()) {
                        UnderwritingRulesUtils.DriverDetailCondition driverDetailCondition =
                                new UnderwritingRulesUtils.DriverDetailCondition(drivers);
                        evaluator.addCondition(driverDetailCondition);
                    }
                    UnderwritingRulesUtils.TargaCondition targaCondition =
                            new UnderwritingRulesUtils.TargaCondition(vehicleExposure.element().elements());
                    evaluator.addCondition(targaCondition);
                    UnderwritingRulesUtils.TrackCondition trackCondition =
                            new UnderwritingRulesUtils.TrackCondition(vehicleExposure.element().elements());
                    evaluator.addCondition(trackCondition);
                }
            }
        });

        UnderwritingRulesUtils.SumInsuredCondition sumInsuredCondition =
                new UnderwritingRulesUtils.SumInsuredCondition(totalSumInsured, UnderwritingRulesUtils.ProductType.CLASSIC);
        UnderwritingRulesUtils.TotalSumInsuredCondition totalSumInsuredCondition =
                new UnderwritingRulesUtils.TotalSumInsuredCondition(totalSumInsured, element);
        UnderwritingRulesUtils.LicenceDisclosureCondition licenceCondition =
                new UnderwritingRulesUtils.LicenceDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.LicenseLossMoreThanTwelve licenseLossMoreThanTwelve =
                new UnderwritingRulesUtils.LicenseLossMoreThanTwelve(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition convictionOverSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition convictionWithinSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition insuranceCancelledDeclinedCondition =
                new UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PendingProsecutionCondition pendingProsecutionCondition =
                new UnderwritingRulesUtils.PendingProsecutionCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.BankruptcyCondition bankruptcyCondition =
                new UnderwritingRulesUtils.BankruptcyCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ClaimDeclinedCondition claimDeclinedCondition =
                new UnderwritingRulesUtils.ClaimDeclinedCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsDisclosureCondition accidentsCondition =
                new UnderwritingRulesUtils.AccidentsDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition accidentsTwoOrMoreDisclosureCondition =
                new UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PriorClaimWithLastTweleve priorClaimWithLastTweleve =
                new UnderwritingRulesUtils.PriorClaimWithLastTweleve(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.GTMembershipCondition gtMembershipCondition =
                new UnderwritingRulesUtils.GTMembershipCondition(segment.GTClubMembershipExposure());
        evaluator.addCondition(gtMembershipCondition);

        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(totalSumInsuredCondition);
        evaluator.addCondition(licenceCondition);
        evaluator.addCondition(licenseLossMoreThanTwelve);
        evaluator.addCondition(convictionOverSevenDisclosureCondition);
        evaluator.addCondition(convictionWithinSevenDisclosureCondition);
        evaluator.addCondition(insuranceCancelledDeclinedCondition);
        evaluator.addCondition(pendingProsecutionCondition);
        evaluator.addCondition(bankruptcyCondition);
        evaluator.addCondition(claimDeclinedCondition);
        evaluator.addCondition(accidentsCondition);
        evaluator.addCondition(accidentsTwoOrMoreDisclosureCondition);
        evaluator.addCondition(priorClaimWithLastTweleve);

        return getRequiredLevel(evaluator.evaluateConditions());
    }

    public static String evaluateMotorcycleCoverSegment(MotorcycleCoverSegment segment, BigDecimal totalSumInsured, List<Element> element) {
        UnderwritingRulesUtils.Evaluator evaluator = new UnderwritingRulesUtils.Evaluator();

        segment.motorcycleVehicleExposures().forEach(vehicleExposure -> {
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();

                if (details != null) {
                    UnderwritingRulesUtils.VehicleKartTypeCondition vehicleKartTypeCondition =
                            new UnderwritingRulesUtils.VehicleKartTypeCondition(details);
                    UnderwritingRulesUtils.VehicleOtherTypeCondition vehicleOtherTypeCondition =
                            new UnderwritingRulesUtils.VehicleOtherTypeCondition(details);
                    UnderwritingRulesUtils.VehicleClassificationCondition vehicleClassCondition =
                            new UnderwritingRulesUtils.VehicleClassificationCondition(details);
                    UnderwritingRulesUtils.VehicleNotGarageStorageCondition vehicleNotGarageStorageCondition =
                            new UnderwritingRulesUtils.VehicleNotGarageStorageCondition(details);
                    UnderwritingRulesUtils.BusinessUseCartageCondition businessUseCartageCondition =
                            new UnderwritingRulesUtils.BusinessUseCartageCondition(details);
                    UnderwritingRulesUtils.BusinessUseOtherCondition businessUseOtherCondition =
                            new UnderwritingRulesUtils.BusinessUseOtherCondition(details);
                    UnderwritingRulesUtils.VehicleModificationCondition vehicleModOtherCondition =
                            new UnderwritingRulesUtils.VehicleModificationCondition(details);
                    UnderwritingRulesUtils.VehicleStolenCondition vehicleStolenCondition =
                            new UnderwritingRulesUtils.VehicleStolenCondition(details);
                    evaluator.addCondition(vehicleKartTypeCondition);
                    evaluator.addCondition(vehicleOtherTypeCondition);
                    evaluator.addCondition(vehicleClassCondition);
                    evaluator.addCondition(vehicleNotGarageStorageCondition);
                    evaluator.addCondition(businessUseCartageCondition);
                    evaluator.addCondition(businessUseOtherCondition);
                    evaluator.addCondition(vehicleModOtherCondition);
                    evaluator.addCondition(vehicleStolenCondition);

                    List<NamedDriverDetails> drivers = vehicleExposure.data().vehicleDetails().namedDriverDetails();
                    if (drivers != null && !drivers.isEmpty()) {
                        UnderwritingRulesUtils.DriverDetailCondition driverDetailCondition =
                                new UnderwritingRulesUtils.DriverDetailCondition(drivers);
                        evaluator.addCondition(driverDetailCondition);
                    }
                    UnderwritingRulesUtils.TargaCondition targaCondition =
                            new UnderwritingRulesUtils.TargaCondition(vehicleExposure.element().elements());
                    evaluator.addCondition(targaCondition);
                    UnderwritingRulesUtils.TrackCondition trackCondition =
                            new UnderwritingRulesUtils.TrackCondition(vehicleExposure.element().elements());
                    evaluator.addCondition(trackCondition);
                }
            }
        });

        UnderwritingRulesUtils.SumInsuredCondition sumInsuredCondition =
                new UnderwritingRulesUtils.SumInsuredCondition(totalSumInsured, UnderwritingRulesUtils.ProductType.MOTORCYCLE);
        UnderwritingRulesUtils.TotalSumInsuredCondition totalSumInsuredCondition =
                new UnderwritingRulesUtils.TotalSumInsuredCondition(totalSumInsured, element);
        UnderwritingRulesUtils.LicenceDisclosureCondition licenceCondition =
                new UnderwritingRulesUtils.LicenceDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.LicenseLossMoreThanTwelve licenseLossMoreThanTwelve =
                new UnderwritingRulesUtils.LicenseLossMoreThanTwelve(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition convictionOverSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionOverSevenDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition convictionWithinSevenDisclosureCondition =
                new UnderwritingRulesUtils.ConvictionWithinSevenDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition insuranceCancelledDeclinedCondition =
                new UnderwritingRulesUtils.InsuranceCancelledDeclinedCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PendingProsecutionCondition pendingProsecutionCondition =
                new UnderwritingRulesUtils.PendingProsecutionCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.BankruptcyCondition bankruptcyCondition =
                new UnderwritingRulesUtils.BankruptcyCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.ClaimDeclinedCondition claimDeclinedCondition =
                new UnderwritingRulesUtils.ClaimDeclinedCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsDisclosureCondition accidentsCondition =
                new UnderwritingRulesUtils.AccidentsDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition accidentsTwoOrMoreDisclosureCondition =
                new UnderwritingRulesUtils.AccidentsTwoOrMoreDisclosureCondition(segment.data().policyDisclosureDetails());
        UnderwritingRulesUtils.PriorClaimWithLastTweleve priorClaimWithLastTweleve =
                new UnderwritingRulesUtils.PriorClaimWithLastTweleve(segment.data().policyDisclosureDetails());

        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(totalSumInsuredCondition);
        evaluator.addCondition(licenceCondition);
        evaluator.addCondition(licenseLossMoreThanTwelve);
        evaluator.addCondition(convictionOverSevenDisclosureCondition);
        evaluator.addCondition(convictionWithinSevenDisclosureCondition);
        evaluator.addCondition(insuranceCancelledDeclinedCondition);
        evaluator.addCondition(pendingProsecutionCondition);
        evaluator.addCondition(bankruptcyCondition);
        evaluator.addCondition(claimDeclinedCondition);
        evaluator.addCondition(accidentsCondition);
        evaluator.addCondition(accidentsTwoOrMoreDisclosureCondition);
        evaluator.addCondition(priorClaimWithLastTweleve);

        return getRequiredLevel(evaluator.evaluateConditions());
    }



    private static String getRequiredLevel(int level) {
        return switch (level) {
            case 0 -> "0";
            case 1 -> "1";
            case 2 -> "2";
            case 3 -> "3";
            case 4 -> "4";
            default -> {
                logger.warn("Unexpected authority level: {}", level);
                yield "0";
            }
        };
    }
}