package com.socotra.deployment.customer;

import com.socotra.coremodel.*;
import com.socotra.coremodel.TransactionPricing;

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
import java.util.concurrent.atomic.AtomicBoolean;
public class ManualReviewUtils {
    private static final Logger logger = LoggerFactory.getLogger(ManualReviewUtils.class);

    public enum ProductType {
        PRESTIGE, CLASSIC, MOTORCYCLE
    }

    public interface Condition {
        ConditionResult evaluate();
    }

    public interface ConditionEvaluator {
        ConditionResult evaluate(Condition condition);
    }
    public static class ConditionResult {
        private final String conditionName;
        private final boolean triggered;
        private final String note;

        public ConditionResult(String conditionName, boolean triggered, String note) {
            this.conditionName = conditionName;
            this.triggered = triggered;
            this.note = note;
        }

        public String getConditionName() {
            return conditionName;
        }

        public boolean isTriggered() {
            return triggered;
        }

        public String getNote() {
            return note;
        }

        @Override
        public String toString() {
            return conditionName + " [triggered=" + triggered + ", note=" + note + "]";
        }
    }

    // Evaluator for Manual Review Conditions
    public static class ManualReviewEvaluator implements ConditionEvaluator {
        private final List<Condition> conditions = new ArrayList<>();

        public void addCondition(Condition condition) {
            conditions.add(condition);
        }

        @Override
        public ConditionResult evaluate(Condition condition) {
            return condition.evaluate();
        }

        public List<ConditionResult> evaluateConditions() {
            List<ConditionResult> results = new ArrayList<>();
            for (Condition condition : conditions) {
                results.add(condition.evaluate());
            }
            return results;
        }

        // Returns true if any condition is triggered
        public boolean isManualReviewRequired() {
            List<ConditionResult> results = evaluateConditions();
            for (ConditionResult result : results) {
                if (result.isTriggered()) {
                    return true;
                }
            }
            return false;
        }

        // Returns all notes of triggered conditions (for logging)
        public List<String> getTriggeredNotes() {
            List<String> notes = new ArrayList<>();
            List<ConditionResult> results = evaluateConditions();
            for (ConditionResult result : results) {
                if (result.isTriggered()) {
                    notes.add(result.getNote());
                }
            }
            return notes;
        }
    }

    public static class SumInsuredManualReviewCondition implements Condition {
        private final BigDecimal totalSumInsured;
        private final ProductType productType;

        public SumInsuredManualReviewCondition(BigDecimal totalSumInsured, ProductType productType) {
            this.totalSumInsured = totalSumInsured;
            this.productType = productType;
        }

        @Override
        public ConditionResult evaluate() {
            boolean triggered = false;
            String note = "";

            if (productType == ProductType.CLASSIC || productType == ProductType.PRESTIGE) {
                triggered = totalSumInsured.compareTo(new BigDecimal("200000")) > 0;
                if (triggered) {
                    note = "Sum insured over $200k (" + productType + ")";
                }
            } else if (productType == ProductType.MOTORCYCLE) {
                triggered = totalSumInsured.compareTo(new BigDecimal("40000")) > 0;
                if (triggered) {
                    note = "Sum insured over $40k (MOTORCYCLE)";
                }
            }

            return new ConditionResult("SumInsuredManualReviewCondition", triggered, note);
        }
    }

    public static class VehicleClassManualReviewCondition implements Condition {
        private final String vehicleClass;

        public VehicleClassManualReviewCondition(String vehicleClass) {
            this.vehicleClass = vehicleClass;
        }

        @Override
        public ConditionResult evaluate() {
            boolean triggered = "ACO".equalsIgnoreCase(vehicleClass);
            String note = triggered ? "Vehicle Class is ACO" : "";
            return new ConditionResult("VehicleClassManualReviewCondition", triggered, note);
        }
    }

    public static class BespokeTermsManualReviewCondition implements Condition {
        private final String combinedNotes;

        public BespokeTermsManualReviewCondition(String combinedNotes) {
            this.combinedNotes = combinedNotes;
        }

        @Override
        public ConditionResult evaluate() {
            boolean triggered = combinedNotes != null && !combinedNotes.isEmpty();
            String note = triggered ? "Policy has bespoke terms: " + combinedNotes : "";
            return new ConditionResult("BespokeTermsManualReviewCondition", triggered, note);
        }
    }

   public static class TargaTrackManualReviewCondition implements Condition {
        private final List<Element> vehicleExposureElements;
        private final List<String> optionalExtensions = Arrays.asList(
            "OptionalTrackDayPolicy",
                "OptionalTargaTourPolicy"
        );

        public TargaTrackManualReviewCondition(Collection<Element> elements) {
            this.vehicleExposureElements = new ArrayList<>(elements);
        }

        @Override
        public ConditionResult evaluate() {
            boolean triggered = false;
            List<String> detectedExtensions = new ArrayList<>();

            for (Element mainCoverageElement : vehicleExposureElements) {
                if (mainCoverageElement.elements() == null || mainCoverageElement.elements().isEmpty()) {
                    continue;
                }

                for (Element extension : mainCoverageElement.elements()) {
                    String type = extension.type();
                    if (!optionalExtensions.contains(type)) {
                        continue;
                    }

                    logger.info("TARGA/TRACK EXTENSION FOUND: {}", type);

                    Map<String, Object> data = extension.data();
                    if (data != null && !data.isEmpty()) {
                        triggered = true;
                        detectedExtensions.add(type);
                        logger.info("MANUAL REVIEW TRIGGERED: {} contains data ", type);
                    } else {
                        logger.info("{} has no data", type);
                    }
                }
            }

            String note = triggered
                    ? String.join(", ", detectedExtensions) + " contain data"
                    : "";

            return new ConditionResult("TargaTrackManualReviewCondition", triggered, note);
        }
    }

    public static class PremiumAdjustmentsCondition implements Condition {
        private final UnderwritingDetails underwritingDetails;

        public PremiumAdjustmentsCondition(UnderwritingDetails underwritingDetails) {
            this.underwritingDetails = underwritingDetails;
        }

        @Override
        public ConditionResult evaluate() {
            String conditionName = "Premium Adjustments Non-Zero Check";

            if (underwritingDetails == null) {
                return new ConditionResult(conditionName, false, "UnderwritingDetails is null.");
            }

            boolean triggered = false;
            StringBuilder note = new StringBuilder();

            if (underwritingDetails.claimsAdjustment().compareTo(BigDecimal.ZERO) != 0) {
                triggered = true;
                note.append("claimsAdjustment=").append(underwritingDetails.claimsAdjustment()).append(" ");
            }

            if (underwritingDetails.underwriterPremiumAdjustment().compareTo(BigDecimal.ZERO) != 0) {
                triggered = true;
                note.append("underwriterPremiumAdjustment=").append(underwritingDetails.underwriterPremiumAdjustment()).append(" ");
            }

            if (underwritingDetails.packageDiscount().compareTo(BigDecimal.ZERO) != 0) {
                triggered = true;
                note.append("packageDiscount=").append(underwritingDetails.packageDiscount()).append(" ");
            }

            if (underwritingDetails.serviceMarginAdjustment().compareTo(BigDecimal.ZERO) != 0) {
                triggered = true;
                note.append("serviceMarginAdjustment=").append(underwritingDetails.serviceMarginAdjustment()).append(" ");
            }

            if (!triggered) {
                note.append("All premium adjustments are zero.");
            }

            return new ConditionResult(conditionName, triggered, note.toString());
        }
    }

    public static class GapToBookCondition implements Condition {

        private final TransactionPricing transactionPricing;

        public GapToBookCondition(TransactionPricing transactionPricing) {
            this.transactionPricing = transactionPricing;
        }

        @Override
        public ConditionResult evaluate() {
            String conditionName = "Gap to Book Condition";
            AtomicBoolean triggered = new AtomicBoolean(false);
            StringBuilder note = new StringBuilder();

            if (transactionPricing == null) {
                return new ConditionResult(conditionName, false, "No transaction pricing items found.");
            }

            transactionPricing.items().stream()
                .filter(charge -> "renewalBookGapToBook".equalsIgnoreCase(charge.chargeType()))
                .forEach(charge -> {
                    BigDecimal rate = charge.rate();
                    BigDecimal amount = charge.amount();
                    String tag = charge.tag().orElse("");

                    logger.info(String.format("Gap to Book Charge Found - Rate: %s, Amount: %s, Tag: %s", rate, amount, tag));

                    // 20% rule
                    if (amount.compareTo(new BigDecimal("20")) > 0 || amount.compareTo(new BigDecimal("-20")) < 0) {
                        triggered.set(true);

                            // determine type for note
                            String target = "Vehicle";
                            if (tag != null && !tag.isEmpty()) {
                                if (tag.contains("Vehicle")) {
                                    target = "Vehicle";
                                } else if (tag.contains("Location") || tag.contains("Spares & Accessories")) {
                                    target = "Extension - Location / Spares & Accessories";
                                } else if (tag.contains("TRL") || tag.contains("Trailer")) {
                                    target = "Extension - Trailer";
                                } else {
                                    target = "Extension";
                                }
                            }

                    if (note.length() > 0) {
                        note.append(", ");
                    }                           

                    note.append(String.format(
                            "%s Renewal Gap to Book exceeds 20%% (rate %.2f%%, amount %s)",
                            target, rate, amount
                    ));
                }
            });

            if (!triggered.get()) {
                note.append("Gap to Book within 20%.");
            }

            return new ConditionResult(conditionName, triggered.get(), note.toString());
        }
    }


    private static String getCombinedBespokeTermsNotes(Object segment, boolean vehicleExposureBespokeTerms) {
        StringBuilder noteBuilder = new StringBuilder();

        // Vehicle bespoke terms
        if (vehicleExposureBespokeTerms) {
            noteBuilder.append("Vehicle bespoke terms present. ");
        }

        // CLASSIC 
        if (segment instanceof ClassicCoverSegment classicSegment) {
            if (classicSegment.data().trailerExposureUIFlag()) {
                classicSegment.trailerExposures().forEach(trailer -> {
                    Object bespokeTerms = trailer.data().bespokeTerms();
                    if (bespokeTerms != null && !bespokeTerms.toString().isEmpty()) {
                        noteBuilder.append("Trailer bespoke terms present. ");
                    }
                });
            }

            if (classicSegment.data().locationExposureUIFlag()) {
                classicSegment.partsAccessoriesLocationExposures().forEach(parts -> {
                    Object bespokeTerms = parts.data().bespokeTerms();
                    if (bespokeTerms != null && !bespokeTerms.toString().isEmpty()) {
                        noteBuilder.append("Parts & Accessories bespoke terms present. ");
                    }
                });
            }
        }

        // PRESTIGE 
        else if (segment instanceof PrestigeCoverSegment prestigeSegment) {
            if (prestigeSegment.data().trailerExposureUIFlag()) {
                prestigeSegment.trailerExposures().forEach(trailer -> {
                    Object bespokeTerms = trailer.data().bespokeTerms();
                    if (bespokeTerms != null && !bespokeTerms.toString().isEmpty()) {
                        noteBuilder.append("Trailer bespoke terms present. ");
                    }
                });
            }

            if (prestigeSegment.data().locationExposureUIFlag()) {
                prestigeSegment.partsAccessoriesLocationExposures().forEach(parts -> {
                    Object bespokeTerms = parts.data().bespokeTerms();
                    if (bespokeTerms != null && !bespokeTerms.toString().isEmpty()) {
                        noteBuilder.append("Parts & Accessories bespoke terms present. ");
                    }
                });
            }
        }

        // MOTORCYCLE (does motorcycle have these exposures?)
        else if (segment instanceof MotorcycleCoverSegment motorcycleSegment) {
            if (motorcycleSegment.data().trailerExposureUIFlag()) {
                motorcycleSegment.trailerExposures().forEach(trailer -> {
                    Object bespokeTerms = trailer.data().bespokeTerms();
                    if (bespokeTerms != null && !bespokeTerms.toString().isEmpty()) {
                        noteBuilder.append("Trailer bespoke terms present. ");
                    }
                });
            }

            if (motorcycleSegment.data().locationExposureUIFlag()) {
                motorcycleSegment.partsAccessoriesLocationExposures().forEach(parts -> {
                    Object bespokeTerms = parts.data().bespokeTerms();
                    if (bespokeTerms != null && !bespokeTerms.toString().isEmpty()) {
                        noteBuilder.append("Parts & Accessories bespoke terms present. ");
                    }
                });
            }
        }

        String note = noteBuilder.toString().trim();

        if (note.isEmpty()) {
            logger.info("Bespoke terms: none found across all exposures.");
        } else {
            logger.info("Bespoke terms found: {}", note);
        }

        return note;
    }



    public static List<ManualReviewUtils.ConditionResult> evaluateManualReviewForClassicSegment(ClassicCoverSegment segment, BigDecimal totalSumInsured, List<Element> elements, TransactionPricing pricing) {
        ManualReviewUtils.ManualReviewEvaluator evaluator = new ManualReviewUtils.ManualReviewEvaluator();

        segment.classicVehicleExposures().forEach(vehicleExposure -> {

           logger.info("BESPOKE TERMS: {}", vehicleExposure.data().bespokeTerms());
            
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();
                UnderwritingDetails uwDetails = null;

                if (details != null) {
                    ManualReviewUtils.VehicleClassManualReviewCondition vehicleClassCondition =
                            new ManualReviewUtils.VehicleClassManualReviewCondition(details.vehicleClassification());
                    evaluator.addCondition(vehicleClassCondition);
                }

                boolean hasBespokeTerms = false;
                if (vehicleExposure.data().bespokeTerms() != null 
                        && !vehicleExposure.data().bespokeTerms().isEmpty()) {
                    hasBespokeTerms = true;
                }

                String combinedNotes = getCombinedBespokeTermsNotes(segment, hasBespokeTerms);

                if (details.underwritingDetails() != null) {
                    uwDetails = details.underwritingDetails();    
                }

                logger.info("UW DETAILS: {}", details.underwritingDetails());

                
                ManualReviewUtils.BespokeTermsManualReviewCondition bespokeTermsCondition =
                        new ManualReviewUtils.BespokeTermsManualReviewCondition(combinedNotes);
                ManualReviewUtils.TargaTrackManualReviewCondition targaTrackCondition =
                        new ManualReviewUtils.TargaTrackManualReviewCondition(vehicleExposure.element().elements());
                ManualReviewUtils.PremiumAdjustmentsCondition premiumAdjustmentCondition =
                        new ManualReviewUtils.PremiumAdjustmentsCondition(uwDetails);

                evaluator.addCondition(bespokeTermsCondition);
                evaluator.addCondition(targaTrackCondition);
                evaluator.addCondition(premiumAdjustmentCondition);

                logger.info("PREMIUM ADJUSTMENT: {}", premiumAdjustmentCondition.evaluate());
            }
        });

        

        ManualReviewUtils.SumInsuredManualReviewCondition sumInsuredCondition =
            new ManualReviewUtils.SumInsuredManualReviewCondition(totalSumInsured, ManualReviewUtils.ProductType.CLASSIC);
        ManualReviewUtils.GapToBookCondition gapToBookCondition =
            new ManualReviewUtils.GapToBookCondition(pricing);


        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(gapToBookCondition);

        List<ManualReviewUtils.ConditionResult> results = evaluator.evaluateConditions();

        boolean manualReviewRequired = false;


        List<ManualReviewUtils.ConditionResult> triggeredResults = new ArrayList<>();
            for (ManualReviewUtils.ConditionResult result : results) {
                if (result.isTriggered()) {
                    triggeredResults.add(result);
                }
            }

            if (!triggeredResults.isEmpty()) {
                logger.warn("MANUAL REVIEW REQUIRED:");
                for (ManualReviewUtils.ConditionResult result : triggeredResults) {
                    logger.warn("Triggered Condition: {} | Note: {}", result.getConditionName(), result.getNote());
                }
            }

        
        return results;
    }

    public static List<ManualReviewUtils.ConditionResult> evaluateManualReviewForPrestigeSegment(PrestigeCoverSegment segment, BigDecimal totalSumInsured, List<Element> elements, TransactionPricing pricing) {
        ManualReviewUtils.ManualReviewEvaluator evaluator = new ManualReviewUtils.ManualReviewEvaluator();

        segment.prestigeVehicleExposures().forEach(vehicleExposure -> {

           logger.info("BESPOKE TERMS: {}", vehicleExposure.data().bespokeTerms());
            
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();
                UnderwritingDetails uwDetails = null;

                if (details != null) {
                    ManualReviewUtils.VehicleClassManualReviewCondition vehicleClassCondition =
                            new ManualReviewUtils.VehicleClassManualReviewCondition(details.vehicleClassification());
                    evaluator.addCondition(vehicleClassCondition);
                }

                boolean hasBespokeTerms = false;
                if (vehicleExposure.data().bespokeTerms() != null 
                        && !vehicleExposure.data().bespokeTerms().isEmpty()) {
                    hasBespokeTerms = true;
                }

                String combinedNotes = getCombinedBespokeTermsNotes(segment, hasBespokeTerms);

                if (details.underwritingDetails() != null) {
                    uwDetails = details.underwritingDetails();    
                }

                
                ManualReviewUtils.BespokeTermsManualReviewCondition bespokeTermsCondition =
                        new ManualReviewUtils.BespokeTermsManualReviewCondition(combinedNotes);
                ManualReviewUtils.TargaTrackManualReviewCondition targaTrackCondition =
                        new ManualReviewUtils.TargaTrackManualReviewCondition(vehicleExposure.element().elements());
                ManualReviewUtils.PremiumAdjustmentsCondition premiumAdjustmentCondition =
                        new ManualReviewUtils.PremiumAdjustmentsCondition(uwDetails);

                evaluator.addCondition(bespokeTermsCondition);
                evaluator.addCondition(targaTrackCondition);
                evaluator.addCondition(premiumAdjustmentCondition);

                logger.info("PREMIUM ADJUSTMENT: {}", premiumAdjustmentCondition.evaluate());
            }
        });

        

        ManualReviewUtils.SumInsuredManualReviewCondition sumInsuredCondition =
            new ManualReviewUtils.SumInsuredManualReviewCondition(totalSumInsured, ManualReviewUtils.ProductType.PRESTIGE);
        ManualReviewUtils.GapToBookCondition gapToBookCondition =
            new ManualReviewUtils.GapToBookCondition(pricing);
        

        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(gapToBookCondition);

        List<ManualReviewUtils.ConditionResult> results = evaluator.evaluateConditions();

        boolean manualReviewRequired = false;


        List<ManualReviewUtils.ConditionResult> triggeredResults = new ArrayList<>();
            for (ManualReviewUtils.ConditionResult result : results) {
                if (result.isTriggered()) {
                    triggeredResults.add(result);
                }
            }

            if (!triggeredResults.isEmpty()) {
                logger.warn("MANUAL REVIEW REQUIRED:");
                for (ManualReviewUtils.ConditionResult result : triggeredResults) {
                    logger.warn("Triggered Condition: {} | Note: {}", result.getConditionName(), result.getNote());
                }
            }

        
        return results;
    }

    public static List<ManualReviewUtils.ConditionResult> evaluateManualReviewForMotorcycleSegment(MotorcycleCoverSegment segment, BigDecimal totalSumInsured, List<Element> elements, TransactionPricing pricing) {
        ManualReviewUtils.ManualReviewEvaluator evaluator = new ManualReviewUtils.ManualReviewEvaluator();

        segment.motorcycleVehicleExposures().forEach(vehicleExposure -> {

           logger.info("BESPOKE TERMS: {}", vehicleExposure.data().bespokeTerms());
            
            if (vehicleExposure.data() != null) {
                VehicleDetails details = vehicleExposure.data().vehicleDetails();
                UnderwritingDetails uwDetails = null;

                if (details != null) {
                    ManualReviewUtils.VehicleClassManualReviewCondition vehicleClassCondition =
                            new ManualReviewUtils.VehicleClassManualReviewCondition(details.vehicleClassification());
                    evaluator.addCondition(vehicleClassCondition);
                }

                boolean hasBespokeTerms = false;
                if (vehicleExposure.data().bespokeTerms() != null 
                        && !vehicleExposure.data().bespokeTerms().isEmpty()) {
                    hasBespokeTerms = true;
                }

                String combinedNotes = getCombinedBespokeTermsNotes(segment, hasBespokeTerms);

                if (details.underwritingDetails() != null) {
                    uwDetails = details.underwritingDetails();    
                }

                
                ManualReviewUtils.BespokeTermsManualReviewCondition bespokeTermsCondition =
                        new ManualReviewUtils.BespokeTermsManualReviewCondition(combinedNotes);
                ManualReviewUtils.TargaTrackManualReviewCondition targaTrackCondition =
                        new ManualReviewUtils.TargaTrackManualReviewCondition(vehicleExposure.element().elements());
                ManualReviewUtils.PremiumAdjustmentsCondition premiumAdjustmentCondition =
                        new ManualReviewUtils.PremiumAdjustmentsCondition(uwDetails);

                evaluator.addCondition(bespokeTermsCondition);
                evaluator.addCondition(targaTrackCondition);
                evaluator.addCondition(premiumAdjustmentCondition);

                logger.info("PREMIUM ADJUSTMENT: {}", premiumAdjustmentCondition.evaluate());
            }
        });

        

        ManualReviewUtils.SumInsuredManualReviewCondition sumInsuredCondition =
            new ManualReviewUtils.SumInsuredManualReviewCondition(totalSumInsured, ManualReviewUtils.ProductType.MOTORCYCLE);
        ManualReviewUtils.GapToBookCondition gapToBookCondition =
            new ManualReviewUtils.GapToBookCondition(pricing);

        evaluator.addCondition(sumInsuredCondition);
        evaluator.addCondition(gapToBookCondition);

        List<ManualReviewUtils.ConditionResult> results = evaluator.evaluateConditions();

        boolean manualReviewRequired = false;


        List<ManualReviewUtils.ConditionResult> triggeredResults = new ArrayList<>();
            for (ManualReviewUtils.ConditionResult result : results) {
                if (result.isTriggered()) {
                    triggeredResults.add(result);
                }
            }

            if (!triggeredResults.isEmpty()) {
                logger.warn("MANUAL REVIEW REQUIRED:");
                for (ManualReviewUtils.ConditionResult result : triggeredResults) {
                    logger.warn("Triggered Condition: {} | Note: {}", result.getConditionName(), result.getNote());
                }
            }

        
        return results;
    }
}