package com.socotra.deployment.customer;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RatingResult {
    private Policy policy;
    private static final Logger logger = LoggerFactory.getLogger(RatingResult.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final JavaTimeModule timeModule = new JavaTimeModule();

    public RatingResult(Policy policy) {
        this.policy = policy;
    }

    public RatingResult() {
    }

    @Override
    public String toString() {
        return "RatingResult{" +
                "policy=" + policy +
                '}';
    }

    public Policy getPolicy() {
        return policy;
    }

    public void setPolicy(Policy policy) {
        this.policy = policy;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Policy {
        private String policyNumber;
        private String productType;
        private String ratingModel;
        private String ratingVersion;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        private LocalDate ratingEffectiveDate;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        private LocalDateTime startDate;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        private LocalDateTime endDate;
        private String transactionType;
        private String currency;
        private List<Extension> extensions;
        private List<RiskItem> riskItems;

        public Policy(String policyNumber, String productType, String ratingModel, String ratingVersion, LocalDate ratingEffectiveDate, LocalDateTime startDate, LocalDateTime endDate, String transactionType, String currency, List<Extension> extensions, List<RiskItem> riskItems) {
            this.policyNumber = policyNumber;
            this.productType = productType;
            this.ratingModel = ratingModel;
            this.ratingVersion = ratingVersion;
            this.ratingEffectiveDate = ratingEffectiveDate;
            this.startDate = startDate;
            this.endDate = endDate;
            this.transactionType = transactionType;
            this.currency = currency;
            this.extensions = extensions;
            this.riskItems = riskItems;
        }

        public Policy() {
        }

        @Override
        public String toString() {
            return "Policy{" +
                    "policyNumber='" + policyNumber + '\'' +
                    ", productType='" + productType + '\'' +
                    ", ratingModel='" + ratingModel + '\'' +
                    ", ratingVersion='" + ratingVersion + '\'' +
                    ", ratingEffectiveDate=" + ratingEffectiveDate +
                    ", startDate=" + startDate +
                    ", endDate=" + endDate +
                    ", transactionType='" + transactionType + '\'' +
                    ", currency='" + currency + '\'' +
                    ", extensions=" + extensions +
                    ", riskItems=" + riskItems +
                    '}';
        }

        public String getPolicyNumber() {
            return policyNumber;
        }

        public void setPolicyNumber(String policyNumber) {
            this.policyNumber = policyNumber;
        }

        public String getProductType() {
            return productType;
        }

        public void setProductType(String productType) {
            this.productType = productType;
        }

        public String getRatingModel() {
            return ratingModel;
        }

        public void setRatingModel(String ratingModel) {
            this.ratingModel = ratingModel;
        }

        public String getRatingVersion() {
            return ratingVersion;
        }

        public void setRatingVersion(String ratingVersion) {
            this.ratingVersion = ratingVersion;
        }

        public LocalDate getRatingEffectiveDate() {
            return ratingEffectiveDate;
        }

        public void setRatingEffectiveDate(LocalDate ratingEffectiveDate) {
            this.ratingEffectiveDate = ratingEffectiveDate;
        }

        public LocalDateTime getStartDate() {
            return startDate;
        }

        public void setStartDate(LocalDateTime startDate) {
            this.startDate = startDate;
        }

        public LocalDateTime getEndDate() {
            return endDate;
        }

        public void setEndDate(LocalDateTime endDate) {
            this.endDate = endDate;
        }

        public String getTransactionType() {
            return transactionType;
        }

        public void setTransactionType(String transactionType) {
            this.transactionType = transactionType;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public List<Extension> getExtensions() {
            return extensions;
        }

        public void setExtensions(List<Extension> extensions) {
            this.extensions = extensions;
        }

        public List<RiskItem> getRiskItems() {
            return riskItems;
        }

        public void setRiskItems(List<RiskItem> riskItems) {
            this.riskItems = riskItems;
        }
    }

    public static class OverrideResult {
        private BigDecimal fACompanyPremium;
        private BigDecimal fAFENZLevy;
        private BigDecimal fAInvoiceGST;
        private BigDecimal fAInvoicePremium;
        private BigDecimal fAServiceMargin;
        private BigDecimal fAUnderwriterPremium;

        public OverrideResult() {
        }

        public OverrideResult(BigDecimal fACompanyPremium, BigDecimal fAFENZLevy, BigDecimal fAInvoiceGST, BigDecimal fAInvoicePremium, BigDecimal fAServiceMargin, BigDecimal fAUnderwriterPremium) {
            this.fACompanyPremium = fACompanyPremium;
            this.fAFENZLevy = fAFENZLevy;
            this.fAInvoiceGST = fAInvoiceGST;
            this.fAInvoicePremium = fAInvoicePremium;
            this.fAServiceMargin = fAServiceMargin;
            this.fAUnderwriterPremium = fAUnderwriterPremium;
        }

        @Override
        public String toString() {
            return "OverrideDTO{" +
                    "fACompanyPremium=" + fACompanyPremium +
                    ", fAFENZLevy=" + fAFENZLevy +
                    ", fAInvoiceGST=" + fAInvoiceGST +
                    ", fAInvoicePremium=" + fAInvoicePremium +
                    ", fAServiceMargin=" + fAServiceMargin +
                    ", fAUnderwriterPremium=" + fAUnderwriterPremium +
                    '}';
        }

        public BigDecimal getfACompanyPremium() {
            return fACompanyPremium;
        }

        public void setfACompanyPremium(BigDecimal fACompanyPremium) {
            this.fACompanyPremium = fACompanyPremium;
        }

        public BigDecimal getfAFENZLevy() {
            return fAFENZLevy;
        }

        public void setfAFENZLevy(BigDecimal fAFENZLevy) {
            this.fAFENZLevy = fAFENZLevy;
        }

        public BigDecimal getfAInvoiceGST() {
            return fAInvoiceGST;
        }

        public void setfAInvoiceGST(BigDecimal fAInvoiceGST) {
            this.fAInvoiceGST = fAInvoiceGST;
        }

        public BigDecimal getfAInvoicePremium() {
            return fAInvoicePremium;
        }

        public void setfAInvoicePremium(BigDecimal fAInvoicePremium) {
            this.fAInvoicePremium = fAInvoicePremium;
        }

        public BigDecimal getfAServiceMargin() {
            return fAServiceMargin;
        }

        public void setfAServiceMargin(BigDecimal fAServiceMargin) {
            this.fAServiceMargin = fAServiceMargin;
        }

        public BigDecimal getfAUnderwriterPremium() {
            return fAUnderwriterPremium;
        }

        public void setfAUnderwriterPremium(BigDecimal fAUnderwriterPremium) {
            this.fAUnderwriterPremium = fAUnderwriterPremium;
        }
    }

    public static class RiskItem {
        private String number;
        private Vehicle vehicle;
        private Location location;
        private List<BasePremiumDetails> premiumDetails;
        private PremiumAdjustments premiumAdjustments;
        private RenewalFactors renewalFactors;
        private Optional<OverrideResult> overrideDetails;

        public RiskItem(String number, Vehicle vehicle, Location location, List<BasePremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors, Optional<OverrideResult> overrideDetails) {
            this.number = number;
            this.vehicle = vehicle;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = overrideDetails;
        }

        public RiskItem(String number, Vehicle vehicle, Location location, List<BasePremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors) {
            this.number = number;
            this.vehicle = vehicle;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = Optional.empty();
        }

        public RiskItem() {
        }

        @Override
        public String toString() {
            return "RiskItem{" +
                    "number='" + number + '\'' +
                    ", vehicle=" + vehicle +
                    ", location=" + location +
                    ", premiumDetails=" + premiumDetails +
                    ", premiumAdjustments=" + premiumAdjustments +
                    ", renewalFactors=" + renewalFactors +
                    '}';
        }

        public String getNumber() {
            return number;
        }

        public void setNumber(String number) {
            this.number = number;
        }

        public Vehicle getVehicle() {
            return vehicle;
        }

        public void setVehicle(Vehicle vehicle) {
            this.vehicle = vehicle;
        }

        public Location getLocation() {
            return location;
        }

        public void setLocation(Location location) {
            this.location = location;
        }

        public List<BasePremiumDetails> getPremiumDetails() {
            return premiumDetails;
        }

        public void setPremiumDetails(List<BasePremiumDetails> premiumDetails) {
            this.premiumDetails = premiumDetails;
        }

        public PremiumAdjustments getPremiumAdjustments() {
            return premiumAdjustments;
        }

        public void setPremiumAdjustments(PremiumAdjustments premiumAdjustments) {
            this.premiumAdjustments = premiumAdjustments;
        }

        public RenewalFactors getRenewalFactors() {
            return renewalFactors;
        }

        public void setRenewalFactors(RenewalFactors renewalFactors) {
            this.renewalFactors = renewalFactors;
        }

        public Optional<OverrideResult> getOverrideDetails() {
            return overrideDetails;
        }

        public void setOverrideDetails(Optional<OverrideResult> overrideDetails) {
            this.overrideDetails = overrideDetails;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Vehicle {
        private String coverType;
        private String ratingCode;
        private BigDecimal sumInsured;
        private String annualMileage;
        private Party party;
        private String ratingCategoryDescription;
        private BigDecimal standardExcess;

        public Vehicle(String coverType, String ratingCode, BigDecimal sumInsured, String annualMileage, Party party, String ratingCategoryDescription, BigDecimal standardExcess) {
            this.coverType = coverType;
            this.ratingCode = ratingCode;
            this.sumInsured = sumInsured;
            this.annualMileage = annualMileage;
            this.party = party;
            this.ratingCategoryDescription = ratingCategoryDescription;
            this.standardExcess = standardExcess;
        }

        public Vehicle() {
        }

        @Override
        public String toString() {
            return "Vehicle{" +
                    "coverType='" + coverType + '\'' +
                    ", ratingCode='" + ratingCode + '\'' +
                    ", sumInsured=" + sumInsured +
                    ", annualMileage='" + annualMileage + '\'' +
                    ", party=" + party +
                    ", ratingCategoryDescription='" + ratingCategoryDescription + '\'' +
                    ", standardExcess=" + standardExcess +
                    '}';
        }

        public String getCoverType() {
            return coverType;
        }

        public void setCoverType(String coverType) {
            this.coverType = coverType;
        }

        public String getRatingCode() {
            return ratingCode;
        }

        public void setRatingCode(String ratingCode) {
            this.ratingCode = ratingCode;
        }

        public BigDecimal getSumInsured() {
            return sumInsured;
        }

        public void setSumInsured(BigDecimal sumInsured) {
            this.sumInsured = sumInsured;
        }

        public String getAnnualMileage() {
            return annualMileage;
        }

        public void setAnnualMileage(String annualMileage) {
            this.annualMileage = annualMileage;
        }

        public Party getParty() {
            return party;
        }

        public void setParty(Party party) {
            this.party = party;
        }

        public String getRatingCategoryDescription() {
            return ratingCategoryDescription;
        }

        public void setRatingCategoryDescription(String ratingCategoryDescription) {
            this.ratingCategoryDescription = ratingCategoryDescription;
        }

        public BigDecimal getStandardExcess() {
            return standardExcess;
        }

        public void setStandardExcess(BigDecimal standardExcess) {
            this.standardExcess = standardExcess;
        }
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type", visible = true)
    @JsonSubTypes({
            @JsonSubTypes.Type(value = RoadsideAssistanceExtension.class, name = "Roadside Assistance"),
            @JsonSubTypes.Type(value = TrailerExtension.class, name = "Trailer Extension"),
            @JsonSubTypes.Type(value = SparePartsAccessoriesExtension.class, name = "Spare Parts & Accessories"),
    })
    public abstract static class Extension {
        private String type;

        public Extension(String type) {
            this.type = type;
        }

        public Extension() {
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }

    public static class RoadsideAssistanceExtension extends Extension {
        private final String type = "Roadside Assistance";
        private List<PremiumDetails> premiumDetails;

        public RoadsideAssistanceExtension(List<PremiumDetails> premiumDetails) {
            super();
            this.premiumDetails = premiumDetails;
        }

        public RoadsideAssistanceExtension() {
        }

        @Override
        public String toString() {
            return "RoadsideAssistanceExtension{" +
                    "type='" + type + '\'' +
                    ", premiumDetails=" + premiumDetails +
                    '}';
        }

        public List<PremiumDetails> getPremiumDetails() {
            return premiumDetails;
        }

        public void setPremiumDetails(List<PremiumDetails> premiumDetails) {
            this.premiumDetails = premiumDetails;
        }

        @Override
        public String getType() {
            return type;
        }
    }

    public static class TrailerExtension extends Extension {
        private List<RiskItem> riskItems;

        public TrailerExtension(List<RiskItem> riskItems) {
            this.setType("Trailer Extension");
            this.riskItems = riskItems;
        }

        public TrailerExtension() {
        }

        @Override
        public String toString() {
            return "TrailerExtension{" +
                    "riskItems=" + riskItems +
                    ", type='" + this.getType() + '\'' +
                    '}';
        }

        public List<RiskItem> getRiskItems() {
            return riskItems;
        }

        public void setRiskItems(List<RiskItem> riskItems) {
            this.riskItems = riskItems;
        }
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type", visible = true)
    @JsonSubTypes({
            @JsonSubTypes.Type(value = ExpiringPremiumDetails.class, name = "Expiring Premium"),
            @JsonSubTypes.Type(value = PremiumDetails.class, name = "Renewal Book"),
            @JsonSubTypes.Type(value = PremiumDetails.class, name = "Book"),
            @JsonSubTypes.Type(value = PremiumDetails.class, name = "Future Annual Premium")
    })
    public abstract static class BasePremiumDetails {
        private String type;
        private BigDecimal underwriterPremium;


        public BasePremiumDetails(String type, BigDecimal underwriterPremium) {
            this.type = type;
            this.underwriterPremium = underwriterPremium;
        }

        public BasePremiumDetails() {
        }

        @Override
        public String toString() {
            return "BasePremiumDetails{" +
                    "type='" + type + '\'' +
                    ", underwriterPremium=" + underwriterPremium +
                    '}';
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public BigDecimal getUnderwriterPremium() {
            return underwriterPremium;
        }

        public void setUnderwriterPremium(BigDecimal underwriterPremium) {
            this.underwriterPremium = underwriterPremium;
        }
    }

    public static class ExpiringPremiumDetails extends BasePremiumDetails {
        public ExpiringPremiumDetails(String type, BigDecimal underwriterPremium) {
            super(type, underwriterPremium);
        }

        public ExpiringPremiumDetails() {
        }
    }

    public static class PremiumDetails extends BasePremiumDetails {
        private BigDecimal serviceMargin;
        private BigDecimal companyPremium;
        private BigDecimal fENZLevy;
        private BigDecimal invoiceGST;
        private BigDecimal invoicePremium;

        public PremiumDetails(String type, BigDecimal underwriterPremium, BigDecimal serviceMargin, BigDecimal companyPremium, Optional<BigDecimal> fENZLevy, BigDecimal invoiceGST, BigDecimal invoicePremium) {
            super(type, underwriterPremium);
            this.serviceMargin = serviceMargin;
            this.companyPremium = companyPremium;
            this.fENZLevy = fENZLevy.orElse(BigDecimal.ZERO);
            this.invoiceGST = invoiceGST;
            this.invoicePremium = invoicePremium;
        }

        public PremiumDetails() {
            this.fENZLevy = BigDecimal.ZERO;
        }

        @Override
        public String toString() {
            return "PremiumDetails{" +
                    super.toString() +
                    "serviceMargin=" + serviceMargin +
                    ", companyPremium=" + companyPremium +
                    ", fENZLevy=" + fENZLevy +
                    ", invoiceGST=" + invoiceGST +
                    ", invoicePremium=" + invoicePremium +
                    ", type='" + super.type + '\'' +
                    ", underwriterPremium=" + super.underwriterPremium +
                    '}';
        }

        public BigDecimal getServiceMargin() {
            return serviceMargin;
        }

        public void setServiceMargin(BigDecimal serviceMargin) {
            this.serviceMargin = serviceMargin;
        }

        public BigDecimal getCompanyPremium() {
            return companyPremium;
        }

        public void setCompanyPremium(BigDecimal companyPremium) {
            this.companyPremium = companyPremium;
        }

        public BigDecimal getfENZLevy() {
            return fENZLevy;
        }

        public void setfENZLevy(BigDecimal fENZLevy) {
            this.fENZLevy = fENZLevy;
        }

        public BigDecimal getInvoiceGST() {
            return invoiceGST;
        }

        public void setInvoiceGST(BigDecimal invoiceGST) {
            this.invoiceGST = invoiceGST;
        }

        public BigDecimal getInvoicePremium() {
            return invoicePremium;
        }

        public void setInvoicePremium(BigDecimal invoicePremium) {
            this.invoicePremium = invoicePremium;
        }
    }

    public static class SparePartsAccessoriesExtension extends Extension {
        private List<SparePartsAccessoriesRiskItem> riskItems;

        public SparePartsAccessoriesExtension(List<SparePartsAccessoriesRiskItem> riskItems) {
            this.setType("Spare Parts & Accessories");
            this.riskItems = riskItems;
        }

        public SparePartsAccessoriesExtension() {
        }

        @Override
        public String toString() {
            return "SparePartsAccessoriesExtension{" +
                    "riskItems=" + riskItems +
                    ", type='" + this.getType() + '\'' +
                    '}';
        }

        public List<SparePartsAccessoriesRiskItem> getRiskItems() {
            return riskItems;
        }

        public void setRiskItems(List<SparePartsAccessoriesRiskItem> riskItems) {
            this.riskItems = riskItems;
        }
    }

    public static class SparePartsAccessoriesRiskItem  extends RiskItem {
        private String number;
        private SparePartsAndAccessories sparePartsAndAccessories;
        private Location location;
        private List<BasePremiumDetails> premiumDetails;
        private PremiumAdjustments premiumAdjustments;
        private RenewalFactors renewalFactors;
        private Optional<OverrideResult> overrideDetails;

        public SparePartsAccessoriesRiskItem(String number, SparePartsAndAccessories sparePartsAndAccessories, Location location, List<BasePremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors, Optional<OverrideResult> overrideDetails) {
            this.number = number;
            this.sparePartsAndAccessories = sparePartsAndAccessories;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = overrideDetails;
        }

        public SparePartsAccessoriesRiskItem(String number, SparePartsAndAccessories sparePartsAndAccessories, Location location, List<BasePremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors) {
            this.number = number;
            this.sparePartsAndAccessories = sparePartsAndAccessories;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = Optional.empty();
        }

        public SparePartsAccessoriesRiskItem() {
        }

        @Override
        public String toString() {
            return "SparePartsAccessoriesRiskItem{" +
                    "number='" + number + '\'' +
                    ", sparePartsAndAccessories=" + sparePartsAndAccessories +
                    ", location=" + location +
                    ", premiumDetails=" + premiumDetails +
                    ", premiumAdjustments=" + premiumAdjustments +
                    ", renewalFactors=" + renewalFactors +
                    '}';
        }

        public String getNumber() {
            return number;
        }

        public void setNumber(String number) {
            this.number = number;
        }

        public SparePartsAndAccessories getSparePartsAndAccessories() {
            return sparePartsAndAccessories;
        }

        public void setSparePartsAndAccessories(SparePartsAndAccessories sparePartsAndAccessories) {
            this.sparePartsAndAccessories = sparePartsAndAccessories;
        }

        public Location getLocation() {
            return location;
        }

        public void setLocation(Location location) {
            this.location = location;
        }

        public List<BasePremiumDetails> getPremiumDetails() {
            return premiumDetails;
        }

        public void setPremiumDetails(List<BasePremiumDetails> premiumDetails) {
            this.premiumDetails = premiumDetails;
        }

        public PremiumAdjustments getPremiumAdjustments() {
            return premiumAdjustments;
        }

        public void setPremiumAdjustments(PremiumAdjustments premiumAdjustments) {
            this.premiumAdjustments = premiumAdjustments;
        }

        public RenewalFactors getRenewalFactors() {
            return renewalFactors;
        }

        public void setRenewalFactors(RenewalFactors renewalFactors) {
            this.renewalFactors = renewalFactors;
        }

        public Optional<OverrideResult> getOverrideDetails() {
            return overrideDetails;
        }

        public void setOverrideDetails(Optional<OverrideResult> overrideDetails) {
            this.overrideDetails = overrideDetails;
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class SparePartsAndAccessories {
            private String coverType;
            private String ratingCode;
            private BigDecimal sumInsured;
            private Party party;
            private String ratingCategoryDescription;
            private BigDecimal standardExcess;

            public SparePartsAndAccessories(String coverType, String ratingCode, BigDecimal sumInsured, Party party, String ratingCategoryDescription, BigDecimal standardExcess) {
                this.coverType = coverType;
                this.ratingCode = ratingCode;
                this.sumInsured = sumInsured;
                this.party = party;
                this.ratingCategoryDescription = ratingCategoryDescription;
                this.standardExcess = standardExcess;
            }

            public SparePartsAndAccessories() {
            }

            @Override
            public String toString() {
                return "SparePartsAndAccessories{" +
                        "coverType='" + coverType + '\'' +
                        ", ratingCode='" + ratingCode + '\'' +
                        ", sumInsured=" + sumInsured +
                        ", party=" + party +
                        ", ratingCategoryDescription='" + ratingCategoryDescription + '\'' +
                        ", standardExcess=" + standardExcess +
                        '}';
            }

            public String getCoverType() {
                return coverType;
            }

            public void setCoverType(String coverType) {
                this.coverType = coverType;
            }

            public String getRatingCode() {
                return ratingCode;
            }

            public void setRatingCode(String ratingCode) {
                this.ratingCode = ratingCode;
            }

            public BigDecimal getSumInsured() {
                return sumInsured;
            }

            public void setSumInsured(BigDecimal sumInsured) {
                this.sumInsured = sumInsured;
            }

            public Party getParty() {
                return party;
            }

            public void setParty(Party party) {
                this.party = party;
            }

            public String getRatingCategoryDescription() {
                return ratingCategoryDescription;
            }

            public void setRatingCategoryDescription(String ratingCategoryDescription) {
                this.ratingCategoryDescription = ratingCategoryDescription;
            }

            public BigDecimal getStandardExcess() {
                return standardExcess;
            }

            public void setStandardExcess(BigDecimal standardExcess) {
                this.standardExcess = standardExcess;
            }
        }


    }


    public static class Party {
        private int driverAge;

        public Party(int driverAge) {
            this.driverAge = driverAge;
        }

        public Party() {
        }

        @Override
        public String toString() {
            return "Party{" +
                    "driverAge=" + driverAge +
                    '}';
        }

        public int getDriverAge() {
            return driverAge;
        }

        public void setDriverAge(int driverAge) {
            this.driverAge = driverAge;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Location {
        private String addressPostCode;

        public Location(String addressPostCode) {
            this.addressPostCode = addressPostCode;
        }

        public Location() {
        }

        @Override
        public String toString() {
            return "Location{" +
                    ", addressPostcode='" + addressPostCode + '\'' +
                    '}';
        }

        public String getAddressPostCode() {
            return addressPostCode;
        }

        public void setAddressPostCode(String addressPostCode) {
            this.addressPostCode = addressPostCode;
        }
    }

    public static class PremiumAdjustments {
        private BigDecimal claimsAdjustment;
        private BigDecimal underwriterPremiumAdjustment;
        private BigDecimal packageDiscount;
        private BigDecimal serviceMarginAdjustment;

        public PremiumAdjustments(BigDecimal claimsAdjustment, BigDecimal underwriterPremiumAdjustment, BigDecimal packageDiscount, BigDecimal serviceMarginAdjustment) {
            this.claimsAdjustment = claimsAdjustment;
            this.underwriterPremiumAdjustment = underwriterPremiumAdjustment;
            this.packageDiscount = packageDiscount;
            this.serviceMarginAdjustment = serviceMarginAdjustment;
        }

        public PremiumAdjustments() {
        }

        @Override
        public String toString() {
            return "PremiumAdjustments{" +
                    "claimsAdjustment=" + claimsAdjustment +
                    ", underwriterPremiumAdjustment=" + underwriterPremiumAdjustment +
                    ", packageDiscount=" + packageDiscount +
                    ", serviceMarginAdjustment=" + serviceMarginAdjustment +
                    '}';
        }

        public BigDecimal getClaimsAdjustment() {
            return claimsAdjustment;
        }

        public void setClaimsAdjustment(BigDecimal claimsAdjustment) {
            this.claimsAdjustment = claimsAdjustment;
        }

        public BigDecimal getUnderwriterPremiumAdjustment() {
            return underwriterPremiumAdjustment;
        }

        public void setUnderwriterPremiumAdjustment(BigDecimal underwriterPremiumAdjustment) {
            this.underwriterPremiumAdjustment = underwriterPremiumAdjustment;
        }

        public BigDecimal getPackageDiscount() {
            return packageDiscount;
        }

        public void setPackageDiscount(BigDecimal packageDiscount) {
            this.packageDiscount = packageDiscount;
        }

        public BigDecimal getServiceMarginAdjustment() {
            return serviceMarginAdjustment;
        }

        public void setServiceMarginAdjustment(BigDecimal serviceMarginAdjustment) {
            this.serviceMarginAdjustment = serviceMarginAdjustment;
        }
    }

    public static class RenewalFactors {
        private BigDecimal inflightRenewalMultiplier;
        private BigDecimal activeRenewalMultiplier;
        private BigDecimal expiringGapToBook;
        private BigDecimal renewalBookGapToBook;
        private BigDecimal fAPGapToBook;

        public RenewalFactors(BigDecimal inflightRenewalMultiplier, BigDecimal activeRenewalMultiplier, BigDecimal expiringGapToBook, BigDecimal renewalBookGapToBook, BigDecimal fAPGapToBook) {
            this.inflightRenewalMultiplier = inflightRenewalMultiplier;
            this.activeRenewalMultiplier = activeRenewalMultiplier;
            this.expiringGapToBook = expiringGapToBook;
            this.renewalBookGapToBook = renewalBookGapToBook;
            this.fAPGapToBook = fAPGapToBook;
        }

        public RenewalFactors() {
        }

        @Override
        public String toString() {
            return "RenewalFactors{" +
                    "inflightRenewalMultiplier=" + inflightRenewalMultiplier +
                    ", activeRenewalMultiplier=" + activeRenewalMultiplier +
                    ", expiringGapToBook=" + expiringGapToBook +
                    ", renewalBookGapToBook=" + renewalBookGapToBook +
                    ", fAPGapToBook=" + fAPGapToBook +
                    '}';
        }

        public BigDecimal getInflightRenewalMultiplier() {
            return inflightRenewalMultiplier;
        }

        public void setInflightRenewalMultiplier(BigDecimal inflightRenewalMultiplier) {
            this.inflightRenewalMultiplier = inflightRenewalMultiplier;
        }

        public BigDecimal getActiveRenewalMultiplier() {
            return activeRenewalMultiplier;
        }

        public void setActiveRenewalMultiplier(BigDecimal activeRenewalMultiplier) {
            this.activeRenewalMultiplier = activeRenewalMultiplier;
        }

        public BigDecimal getExpiringGapToBook() {
            return expiringGapToBook;
        }

        public void setExpiringGapToBook(BigDecimal expiringGapToBook) {
            this.expiringGapToBook = expiringGapToBook;
        }

        public BigDecimal getRenewalBookGapToBook() {
            return renewalBookGapToBook;
        }

        public void setRenewalBookGapToBook(BigDecimal renewalBookGapToBook) {
            this.renewalBookGapToBook = renewalBookGapToBook;
        }

        public BigDecimal getfAPGapToBook() {
            return fAPGapToBook;
        }

        public void setfAPGapToBook(BigDecimal fAPGapToBook) {
            this.fAPGapToBook = fAPGapToBook;
        }
    }
}
