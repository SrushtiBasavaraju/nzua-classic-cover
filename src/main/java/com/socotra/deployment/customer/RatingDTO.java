package com.socotra.deployment.customer;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RatingDTO {
    private Policy policy;
    private static final Logger logger = LoggerFactory.getLogger(RatingDTO.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final JavaTimeModule timeModule = new JavaTimeModule();
    private static final Jdk8Module jdkModule = new Jdk8Module();

    public RatingDTO(Policy policy) {
        this.policy = policy;
    }

    public RatingDTO() {
    }

    @Override
    public String toString() {
        return "RatingDTO{" +
                "policy=" + policy +
                '}';
    }

    public Policy getPolicy() {
        return policy;
    }

    public void setPolicy(Policy policy) {
        this.policy = policy;
    }

    public static class Policy {
        private String policyNumber;
        private String productType;
        private String ratingModel;
        private String ratingVersion;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        private LocalDate ratingEffectiveDate;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        private OffsetDateTime startDate;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
        private OffsetDateTime endDate;
        private String transactionType;
        private String currency;
        private String policyWording;
        private List<Extension> extensions;
        private List<RiskItem> riskItems;
        public Policy(String policyNumber, String productType, String ratingModel, String ratingVersion, LocalDate ratingEffectiveDate, OffsetDateTime startDate, OffsetDateTime endDate, String transactionType, String currency, String policyWording, List<Extension> extensions, List<RiskItem> riskItems) {
            this.policyNumber = policyNumber;
            this.productType = productType;
            this.ratingModel = ratingModel;
            this.ratingVersion = ratingVersion;
            this.ratingEffectiveDate = ratingEffectiveDate;
            this.startDate = startDate;
            this.endDate = endDate;
            this.transactionType = transactionType;
            this.currency = currency;
            this.policyWording = policyWording;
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
                    ", policyWording='" + policyWording + '\'' +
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

        public OffsetDateTime getStartDate() {
            return startDate;
        }

        public void setStartDate(OffsetDateTime startDate) {
            this.startDate = startDate;
        }

        public OffsetDateTime getEndDate() {
            return endDate;
        }

        public void setEndDate(OffsetDateTime endDate) {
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

        public String getPolicyWording() {
            return policyWording;
        }

        public void setPolicyWording(String policyWording) {
            this.policyWording = policyWording;
        }

        public List<Extension> getExtensions() {
            return extensions;
        }

        public List<ExtensionWithRiskItem> getExtensionsWithRiskItems() {
            return extensions.stream()
                    .filter(extension -> extension instanceof ExtensionWithRiskItem)
                    .map(extension -> (ExtensionWithRiskItem) extension)
                    .collect(Collectors.toList());
        }

        public Optional<RatingDTO.RoadsideAssistanceExtension> getRoadsideAssistanceExtension() {
            return extensions.stream()
                    .filter(extension -> extension instanceof RoadsideAssistanceExtension)
                    .map(extension -> (RoadsideAssistanceExtension) extension)
                    .findFirst();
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


    public static class OverrideDTO {
        private BigDecimal fACompanyPremium;
        private BigDecimal fAFENZLevy;
        private BigDecimal fAInvoiceGST;
        private BigDecimal fAInvoicePremium;
        private BigDecimal fAServiceMargin;
        private BigDecimal fAUnderwriterPremium;

        public OverrideDTO() {
        }

        public OverrideDTO(BigDecimal fACompanyPremium, BigDecimal fAFENZLevy, BigDecimal fAInvoiceGST, BigDecimal fAInvoicePremium, BigDecimal fAServiceMargin, BigDecimal fAUnderwriterPremium) {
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

    public abstract static class BaseRiskItem {
        private String number;
        private Location location;
        private List<PremiumDetails> premiumDetails;
        private PremiumAdjustments premiumAdjustments;
        private RenewalFactors renewalFactors;
        private Optional<OverrideDTO> overrideDetails;

        public BaseRiskItem() {
        }

        public BaseRiskItem(String number, Location location, List<PremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors, Optional<OverrideDTO> overrideDetails) {
            this.number = number;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = overrideDetails;
        }

        @Override
        public String toString() {
            return "BaseRiskItem{" +
                    "number='" + number + '\'' +
                    ", location=" + location +
                    ", premiumDetails=" + premiumDetails +
                    ", premiumAdjustments=" + premiumAdjustments +
                    ", renewalFactors=" + renewalFactors +
                    ", overrideDetails=" + overrideDetails +
                    '}';
        }

        public String getNumber() {
            return number;
        }

        public void setNumber(String number) {
            this.number = number;
        }

        public Location getLocation() {
            return location;
        }

        public void setLocation(Location location) {
            this.location = location;
        }

        public List<PremiumDetails> getPremiumDetails() {
            return premiumDetails;
        }

        public void setPremiumDetails(List<PremiumDetails> premiumDetails) {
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

        public Optional<OverrideDTO> getOverrideDetails() {
            return overrideDetails;
        }

        public void setOverrideDetails(Optional<OverrideDTO> overrideDetails) {
            this.overrideDetails = overrideDetails;
        }
    }

    public static class RiskItem extends BaseRiskItem {
        private String number;
        private Vehicle vehicle;
        private Location location;
        private List<PremiumDetails> premiumDetails;
        private PremiumAdjustments premiumAdjustments;
        private RenewalFactors renewalFactors;
        private Optional<OverrideDTO> overrideDetails;

        public RiskItem(String number, Vehicle vehicle, Location location, List<PremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors, Optional<OverrideDTO> overrideDetails) {
            this.number = number;
            this.vehicle = vehicle;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = overrideDetails;
        }

        public RiskItem(String number, Vehicle vehicle, Location location, List<PremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors) {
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

        public List<PremiumDetails> getPremiumDetails() {
            return premiumDetails;
        }

        public void setPremiumDetails(List<PremiumDetails> premiumDetails) {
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

        public Optional<OverrideDTO> getOverrideDetails() {
            return overrideDetails;
        }

        public void setOverrideDetails(OverrideDTO overrideDetails) {
            this.overrideDetails = Optional.of(overrideDetails);
        }
    }


    public static class Vehicle {
        private String coverType;
        private String ratingCode;
        private BigDecimal sumInsured;
        private String annualMileage;
        private Party party;

        public Vehicle(String coverType, String ratingCode, BigDecimal sumInsured, String annualMileage, Party party) {
            this.coverType = coverType;
            this.ratingCode = ratingCode;
            this.sumInsured = sumInsured;
            this.annualMileage = annualMileage;
            this.party = party;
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
    }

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
        private final String type;
        private Optional<OverrideDTO> overrideDetails;


        public RoadsideAssistanceExtension() {
            super();
            this.type = "Roadside Assistance";
            this.overrideDetails = Optional.empty();
        }

        public RoadsideAssistanceExtension(String type) {
            super(type);
            this.type = type;
            this.overrideDetails = Optional.empty();
        }

        public RoadsideAssistanceExtension(String type, Optional<OverrideDTO> overrideDetails) {
            this.type = type;
            this.overrideDetails = overrideDetails;
        }

        @Override
        public String getType() {
            return type;
        }

        public Optional<OverrideDTO> getOverrideDetails() {
            return overrideDetails;
        }

        public void setOverrideDetails(OverrideDTO overrideDetails) {
            this.overrideDetails = Optional.of(overrideDetails);
        }
    }

    public abstract static class ExtensionWithRiskItem<T extends BaseRiskItem> extends Extension {
        private final String type;
        private List<T> riskItems;

        public ExtensionWithRiskItem(String type) {
            this.type = type;
        }

        public ExtensionWithRiskItem(String type, List<T> riskItems) {
            this.type = type;
            this.riskItems = riskItems;
        }

        public ExtensionWithRiskItem() {
            type = "Default Type";
        }

        @Override
        public String getType() {
            return type;
        }

        public List<? extends BaseRiskItem> getRiskItems() {
            return riskItems;
        }

        public void setRiskItems(List<T> riskItems) {
            this.riskItems = riskItems;
        }
    }

    public static class TrailerExtension extends ExtensionWithRiskItem<TrailerRiskItem> {
        private String type = "Trailer Extension";
        private List<TrailerRiskItem> riskItems;

        public TrailerExtension(List<TrailerRiskItem> riskItems) {
            super();
            this.setType(type);
            this.riskItems = riskItems;
        }

        public List<TrailerRiskItem> getRiskItems() {
            return riskItems;
        }

        public void setRiskItems(List<TrailerRiskItem> riskItems) {
            this.riskItems = riskItems;
        }
    }

    public static class TrailerRiskItem extends RiskItem {
        private String number;
        private Vehicle vehicle;
        private Location location;
        private List<PremiumDetails> premiumDetails;
        private PremiumAdjustments premiumAdjustments;
        private RenewalFactors renewalFactors;
        private Optional<OverrideDTO> overrideDetails;

        public TrailerRiskItem(String number, Vehicle vehicle, Location location, List<PremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors, Optional<OverrideDTO> overrideDetails) {
            this.number = number;
            this.vehicle = vehicle;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = overrideDetails;
        }

        public TrailerRiskItem(String number, Vehicle vehicle, Location location, List<PremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors) {
            this.number = number;
            this.vehicle = vehicle;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = Optional.empty();
        }

        public TrailerRiskItem() {
        }

        @Override
        public String toString() {
            return "TrailerRiskItem{" +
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

        public List<PremiumDetails> getPremiumDetails() {
            return premiumDetails;
        }

        public void setPremiumDetails(List<PremiumDetails> premiumDetails) {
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

        public Optional<OverrideDTO> getOverrideDetails() {
            return overrideDetails;
        }

        public void setOverrideDetails(OverrideDTO overrideDetails) {
            this.overrideDetails = Optional.of(overrideDetails);
        }

        public static class TrailerVehicle {
            private String coverType;
            private String ratingCode;
            private BigDecimal sumInsured;
            private final String annualMileage;
            private Party party;

            public TrailerVehicle(String coverType, String ratingCode, BigDecimal sumInsured, Party party) {
                this.coverType = coverType;
                this.ratingCode = ratingCode;
                this.annualMileage = "None";
                this.sumInsured = sumInsured;
                this.party = party;
            }

            public TrailerVehicle() {
                this.annualMileage = "None";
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

            public Party getParty() {
                return party;
            }

            public void setParty(Party party) {
                this.party = party;
            }
        }}

    public static class SparePartsAccessoriesExtension extends ExtensionWithRiskItem<SparePartsAccessoriesRiskItem> {
        private String type = "Spare Parts & Accessories";
        private List<SparePartsAccessoriesRiskItem> riskItems;

        public SparePartsAccessoriesExtension(List<SparePartsAccessoriesRiskItem> riskItems) {
            super();
            this.setType(type);
            this.riskItems = riskItems;
        }

        public List<SparePartsAccessoriesRiskItem> getRiskItems() {
            return riskItems;
        }

        public void setRiskItems(List<SparePartsAccessoriesRiskItem> riskItems) {
            this.riskItems = riskItems;
        }
    }

    public static class SparePartsAccessoriesRiskItem extends RiskItem {
        private String number;
        private SparePartsAndAccessories sparePartsAndAccessories;
        private Location location;
        private List<PremiumDetails> premiumDetails;
        private PremiumAdjustments premiumAdjustments;
        private RenewalFactors renewalFactors;
        private Optional<OverrideDTO> overrideDetails;

        public SparePartsAccessoriesRiskItem(String number, SparePartsAndAccessories sparePartsAndAccessories, Location location, List<PremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors, Optional<OverrideDTO> overrideDetails) {
            this.number = number;
            this.sparePartsAndAccessories = sparePartsAndAccessories;
            this.location = location;
            this.premiumDetails = premiumDetails;
            this.premiumAdjustments = premiumAdjustments;
            this.renewalFactors = renewalFactors;
            this.overrideDetails = overrideDetails;
        }

        public SparePartsAccessoriesRiskItem(String number, SparePartsAndAccessories sparePartsAndAccessories, Location location, List<PremiumDetails> premiumDetails, PremiumAdjustments premiumAdjustments, RenewalFactors renewalFactors) {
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

        public List<PremiumDetails> getPremiumDetails() {
            return premiumDetails;
        }

        public void setPremiumDetails(List<PremiumDetails> premiumDetails) {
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

        public Optional<OverrideDTO> getOverrideDetails() {
            return overrideDetails;
        }

        public void setOverrideDetails(OverrideDTO overrideDetails) {
            this.overrideDetails = Optional.of(overrideDetails);
        }

        public static class SparePartsAndAccessories {
            private String coverType;
            private String ratingCode;
            private BigDecimal sumInsured;
            private String annualMileage;
            private Party party;

            public SparePartsAndAccessories(String coverType, String ratingCode, BigDecimal sumInsured, Party party) {
                this.coverType = coverType;
                this.ratingCode = ratingCode;
                this.sumInsured = sumInsured;
                this.annualMileage = "None";
                this.party = party;
            }

            public SparePartsAndAccessories() {
                this.annualMileage = "None";
            }

            @Override
            public String toString() {
                return "SparePartsAndAccessories{" +
                        "coverType='" + coverType + '\'' +
                        ", ratingCode='" + ratingCode + '\'' +
                        ", sumInsured=" + sumInsured +
                        ", annualMileage='" + annualMileage + '\'' +
                        ", party=" + party +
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
        }


    }

    public static class PremiumDetails {
        private String type;
        private BigDecimal underwriterPremium;

        public PremiumDetails(String type, BigDecimal underwriterPremium) {
            this.type = type;
            this.underwriterPremium = underwriterPremium;
        }

        public PremiumDetails() {
        }

        @Override
        public String toString() {
            return "PremiumDetails{" +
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

    public static class Location {
        private String addressLine1;
        private String addressLine2;
        private String addressSuburb;
        private String addressCity;
        private String addressPostcode;

        public Location(String addressLine1, String addressLine2, String addressSuburb, String addressCity, String addressPostcode) {
            this.addressLine1 = addressLine1;
            this.addressLine2 = (addressLine2 == null) ? "" : addressLine2;
            this.addressSuburb = (addressSuburb == null) ? "" : addressSuburb;
            this.addressCity = addressCity;
            this.addressPostcode = addressPostcode;
        }

        public Location() {
        }

        @Override
        public String toString() {
            return "Location{" +
                    "addressLine1='" + addressLine1 + '\'' +
                    ", addressLine2='" + addressLine2 + '\'' +
                    ", addressSuburb='" + addressSuburb + '\'' +
                    ", addressCity='" + addressCity + '\'' +
                    ", addressPostcode='" + addressPostcode + '\'' +
                    '}';
        }

        public String getAddressLine1() {
            return addressLine1;
        }

        public void setAddressLine1(String addressLine1) {
            this.addressLine1 = addressLine1;
        }

        public String getAddressLine2() {
            return addressLine2;
        }

        public void setAddressLine2(String addressLine2) {
            this.addressLine2 = addressLine2;
        }

        public String getAddressSuburb() {
            return addressSuburb;
        }

        public void setAddressSuburb(String addressSuburb) {
            this.addressSuburb = addressSuburb;
        }

        public String getAddressCity() {
            return addressCity;
        }

        public void setAddressCity(String addressCity) {
            this.addressCity = addressCity;
        }

        public String getAddressPostcode() {
            return addressPostcode;
        }

        public void setAddressPostcode(String addressPostcode) {
            this.addressPostcode = addressPostcode;
        }
    }

    public static class PremiumAdjustments {
        private BigDecimal claimsAdjustment;
        private BigDecimal underwriterPremiumAdjustment;
        private BigDecimal packageDiscount;
        private BigDecimal serviceMarginAdjustment;

        public PremiumAdjustments(BigDecimal claimsAdjustment, BigDecimal underwriterPremiumAdjustment, BigDecimal packageDiscount, BigDecimal serviceMarginAdjustment) {
            this.claimsAdjustment = claimsAdjustment.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
            this.underwriterPremiumAdjustment = underwriterPremiumAdjustment.divide(new BigDecimal("100"), 4,RoundingMode.HALF_UP);
            this.packageDiscount = packageDiscount.divide(new BigDecimal("100"), 4,RoundingMode.HALF_UP);
            this.serviceMarginAdjustment = serviceMarginAdjustment.divide(new BigDecimal("100"), 4,RoundingMode.HALF_UP);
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
        private BigDecimal activeRenewalMultiplier;

        public RenewalFactors(BigDecimal activeRenewalMultiplier) {
            this.activeRenewalMultiplier = activeRenewalMultiplier;
        }

        public RenewalFactors() {
            this.activeRenewalMultiplier = BigDecimal.ONE;
        }

        @Override
        public String toString() {
            return "RenewalFactors{" +
                    "activeRenewalMultiplier=" + activeRenewalMultiplier +
                    '}';
        }

        public BigDecimal getActiveRenewalMultiplier() {
            return activeRenewalMultiplier;
        }

        public void setActiveRenewalMultiplier(BigDecimal activeRenewalMultiplier) {
            this.activeRenewalMultiplier = activeRenewalMultiplier;
        }
    }

    public Map<String, Object> toMap() {
        try {
            mapper.registerModule(timeModule);
            mapper.registerModule(jdkModule);

            Map<String, Object> map = mapper.convertValue(this, new TypeReference<Map<String, Object>>() {});
            logger.info("Request body: " + map.toString());
            return map;
        } catch (Exception e) {
            throw new RuntimeException("Conversion to map failed", e);
        }
    }
}