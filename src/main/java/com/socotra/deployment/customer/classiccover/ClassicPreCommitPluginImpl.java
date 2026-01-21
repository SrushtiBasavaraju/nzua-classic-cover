package com.socotra.deployment.customer.classiccover;
import com.socotra.deployment.customer.*;
import com.socotra.coremodel.*;
import com.socotra.deployment.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.socotra.platform.tools.ULID;

public class ClassicPreCommitPluginImpl implements PreCommitPlugin {
    private static final Logger logger = LoggerFactory.getLogger(ClassicPreCommitPluginImpl.class);
    private static final String LOG_REQ = "=== Precommit request --> \n";
    private static final String LOG_RESP = "=== Precommit response --> \n";
    private final TableLookUpUtils tableLookUpUtils;
    private final Clock clock;
    private final ResourceSelectorFactory resourceSelectorFactory = ResourceSelectorFactory.getInstance();

    public ClassicPreCommitPluginImpl(Clock clock) {
        this.clock = clock;
        this.tableLookUpUtils = new TableLookUpUtils(resourceSelectorFactory);
    }

    public ClassicPreCommitPluginImpl(Clock clock, TableLookUpUtils tableLookUpUtils) {
        this.clock = clock;
        this.tableLookUpUtils = tableLookUpUtils;
    }

    public ClassicPreCommitPluginImpl() {
        this(Clock.systemDefaultZone());
    }

    // ========== Classic QUOTE Pre-Commit Logic ==========
    // NOTE: For whatever changes we need for quote, apply it to the Segment as well
	@Override
	public ClassicCoverQuote preCommit(ClassicCoverQuoteRequest request) {
		ClassicCoverQuote quote = request.quote();
		ULID accountLocator = quote.accountLocator();
		Object accountObj = DataExtractionUtils.fetchAccount(accountLocator);
		BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(quote.element().elements());
		List<ClassicVehicleExposureQuote> updatedVehicleExposures = getUpdatedQuoteVehicleExposures(quote);
		List<Element> elements = DataExtractionUtils.extractVehicleExposureElements(quote.element().elements());

		List<PartsAccessoriesLocationExposureQuote> updatedLocationExposures =
				DataExtractionUtils.fetchUpdatedCalculatedLocationExposureQuote(
						quote.partsAccessoriesLocationExposures().stream().toList()
				);
		List<TrailerExposureQuote> updatedTrailerExposures =
				DataExtractionUtils.fetchUpdatedTrailerExposureQuote(
						quote.trailerExposures().stream().toList()
				);
		RoadsideAssistanceExposureQuote updatedRoadsideAssistanceExposure = null;
		if (quote.roadsideAssistanceExposure() != null && quote.roadsideAssistanceExposure().data() != null) {
			updatedRoadsideAssistanceExposure =
					DataExtractionUtils.fetchUpdatedRoadsideAssistanceExposureQuote(quote.roadsideAssistanceExposure());
		}
		List<CustomCoverageTerm> generatedStandardTerms = CoverageTermUtils.generateStandardCoverageTerms(quote.element().elements());
		PolicyBrokerDetails brokerDetails = DataExtractionUtils.fetchUpdatedBrokerDetails(accountObj, quote.data().broker(), accountLocator);

		Instant startTime = DataExtractionUtils.setTo4PM(quote.startTime().orElseThrow());
		Instant endTime = DataExtractionUtils.setTo4PM(quote.endTime().orElseThrow());

		ClassicCoverQuote updatedQuote = quote.toBuilder()
				.data(
						quote.data().toBuilder()
								.totalSumInsured(totalSumInsured)
								.standardCoverageTerms(generatedStandardTerms)
								.broker(brokerDetails)
								.build()
				)
				.classicVehicleExposures(updatedVehicleExposures)
				.partsAccessoriesLocationExposures(updatedLocationExposures)
				.trailerExposures(updatedTrailerExposures)
				.roadsideAssistanceExposure(updatedRoadsideAssistanceExposure)
				.startTime(startTime)
				.endTime(endTime)
				.build();

		// Evaluate authorityLevel only after the data has been adjusted and calculated
		String authorityLevel = UnderwritingRulesUtils.evaluateAuthorityLevel(updatedQuote, totalSumInsured, elements);
		return updatedQuote.toBuilder()
				.data(
						updatedQuote.data().toBuilder()
								.underwritingAuthorityLevel(authorityLevel)
								.build()
				)
				.build();
	}

    // ========== Classic SEGMENT Pre-Commit Logic ==========
    @Override
    public ClassicCoverSegment preCommit(ClassicCoverRequest request) {
        // DataExtractionUtils.logClassMethods(ClassicCoverSegment.class);
        ClassicCoverSegment segment = request.segment();
		ULID accountLocator = request.policy().accountLocator();
		Object accountObj = DataExtractionUtils.fetchAccount(accountLocator);
        BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(segment.element().elements());
        List<Element> elements = DataExtractionUtils.extractVehicleExposureElements(segment.element().elements());

        List<ClassicVehicleExposurePolicy> updatedVehicleExposures = getUpdatedSegmentVehicleExposures(segment);
        List<PartsAccessoriesLocationExposurePolicy> updatedLocationExposures =
                DataExtractionUtils.fetchUpdatedCalculatedLocationExposurePolicy(
                        segment.partsAccessoriesLocationExposures().stream().toList()
                );
        List<TrailerExposurePolicy> updatedTrailerExposures =
                DataExtractionUtils.fetchUpdatedTrailerExposurePolicy(
                        segment.trailerExposures().stream().toList()
                );
        RoadsideAssistanceExposurePolicy updatedRoadsideAssistanceExposure = null;
        if (segment.roadsideAssistanceExposure() != null && segment.roadsideAssistanceExposure().data() != null) {
            updatedRoadsideAssistanceExposure =
                    DataExtractionUtils.fetchUpdatedRoadsideAssistanceExposurePolicy(segment.roadsideAssistanceExposure());
        }
        List<CustomCoverageTerm> generatedStandardTerms = CoverageTermUtils.generateStandardCoverageTerms(segment.element().elements());
        PolicyBrokerDetails brokerDetails = DataExtractionUtils.fetchUpdatedBrokerDetails(accountObj, segment.data().broker(), accountLocator);

        Instant startTime = DataExtractionUtils.setTo4PM(segment.startTime());
        Instant endTime = DataExtractionUtils.setTo4PM(segment.endTime());

        ClassicCoverSegment updatedSegment = segment.toBuilder()
                .data(
                        segment.data().toBuilder()
                                .totalSumInsured(totalSumInsured)
                                .standardCoverageTerms(generatedStandardTerms)
                                .broker(brokerDetails)
                                .build()
                )
                .classicVehicleExposures(updatedVehicleExposures)
                .partsAccessoriesLocationExposures(updatedLocationExposures)
                .trailerExposures(updatedTrailerExposures)
                .roadsideAssistanceExposure(updatedRoadsideAssistanceExposure)
                .startTime(startTime)
                .endTime(endTime)
                .build();

        // Evaluate authorityLevel only after the data has been adjusted and calculated
        String authorityLevel = UnderwritingRulesUtils.evaluateAuthorityLevel(updatedSegment, totalSumInsured, elements);
        logger.info("UPDATED SEGMENT --- " + updatedSegment);
        return updatedSegment.toBuilder()
                .data(
                        updatedSegment.data().toBuilder()
                                .underwritingAuthorityLevel(authorityLevel)
                                .build()
                )
                .build();
    }

    // ========== Classic TRANSACTION Pre-Commit Logic ==========

    @Override
    public PreCommitTransactionResponse preCommit(ClassicCoverTransactionRequest request) {
        logger.info(LOG_REQ + request.transaction());
        DataExtractionUtils.logClassMethods(ClassicCoverTransactionRequest.class);
        logger.info("DATA POLICY ============= " + request.policy());
        // List structures = new ArrayList<>(request.structures());
        // structures.forEach(structure -> {
        // 	logger.info("STRUCTURE ---> " + structure);
        // });
        // List<ChangeInstructionHolder> cIs = structures.get("changeInstructions");
        // logger.info("DECONSTRUCTED CIS ---> " + cIs);

        PreCommitTransactionResponse response;
        response = DataExtractionUtils.constructPreCommitTransactionResponse(
                request.transaction().transactionCategory(), request.changeInstructions()
        );
        logger.info(LOG_RESP + response);

        if (response == null) return PreCommitPlugin.super.preCommit(request);

        return response;
    }
    // ========== PRIVATE FUNCTIONS ==========

    // NOTE: For whatever changes we need for quote, apply it to the Segment as well
    // Quote Implementation
    private List<ClassicVehicleExposureQuote> getUpdatedQuoteVehicleExposures(ClassicCoverQuote quote) {
        return quote.classicVehicleExposures().stream()
                .map(vehicleExposure -> {
                    VehicleDetails originalDetails = vehicleExposure.data().vehicleDetails();
                    VehicleDetails modifiedVehicleDetails = getModifiedVehicleDetails(originalDetails);
                    var dataBuilder = vehicleExposure.data().toBuilder()
                            .vehicleDetails(modifiedVehicleDetails)
                            .insurerShortName(tableLookUpUtils.getInsurerShortName().CLASSIC_COVER()); // Class: ShortCodeVariables tableLookUpUtils.getInsurerShortName()
                    if (vehicleExposure.data().aggregatedAdditionalTerms() == null) {
                        dataBuilder.aggregatedAdditionalTerms(
                                CoverageTermUtils.generateAdditionalCoverageTerms(vehicleExposure.type())
                        );
                    }
                    return vehicleExposure.toBuilder()
                            .data(dataBuilder.build())
                            .build();
                })
                .toList();
    }

    // Segment Implementation
    private List<ClassicVehicleExposurePolicy> getUpdatedSegmentVehicleExposures(ClassicCoverSegment segment) {
        return segment.classicVehicleExposures().stream()
                .map(vehicleExposure -> {
                    VehicleDetails originalDetails = vehicleExposure.data().vehicleDetails();
                    VehicleDetails modifiedVehicleDetails = getModifiedVehicleDetails(originalDetails);
                    var dataBuilder = vehicleExposure.data().toBuilder()
                            .vehicleDetails(modifiedVehicleDetails)
                            .insurerShortName(tableLookUpUtils.getInsurerShortName().CLASSIC_COVER()); // Class: ShortCodeVariables tableLookUpUtils.getInsurerShortName()
                    if (vehicleExposure.data().aggregatedAdditionalTerms() == null) {
                        dataBuilder.aggregatedAdditionalTerms(
                                CoverageTermUtils.generateAdditionalCoverageTerms(vehicleExposure.type())
                        );
                    }
                    return vehicleExposure.toBuilder()
                            .data(dataBuilder.build())
                            .build();
                }).toList();
    }

    private VehicleDetails getModifiedVehicleDetails(VehicleDetails detail) {
        if (detail == null) {
            return null;
        }
        ArrayList<String> coverTypeSelectionChoices = new ArrayList<String>();
        if (detail.vehicleDescription() != null && !detail.vehicleDescription().isEmpty()) {
            if (!detail.vehicleDescription().equals("Racing, Rally or Offroad Vehicle")) {
                Collections.addAll(coverTypeSelectionChoices,
                        "FCC (Full Comprehensive Cover)",
                        "TPF&T (Third Party Fire & Theft)",
                        "TPO (Third Party Only)",
                        "RLU (Restoration & Laid Up Cover)"
                );
            } else {
                if (detail.vehicleRacingSubClassification() != null &&
                        !detail.vehicleRacingSubClassification().isEmpty())
                {
                    Collections.addAll(coverTypeSelectionChoices, detail.vehicleRacingSubClassification().equals("Rally / Targa")
                            ? "RRC (Road Race Rally Cover)"
                            : "DCC (Dedicated Competition Cover)");
                }
            }
        }

        List<NamedDriverDetails> drivers = detail.namedDriverDetails();
        List<NamedDriverDetails> updatedDrivers = null;
        if (drivers != null && !drivers.isEmpty()) {
            updatedDrivers = drivers.stream().map(driver -> {
                LocalDate driverDOB = driver.vehicleDriverDOB();
                int driverAge = Period.between(driverDOB, (LocalDate.now(clock))).getYears();
                return driver.toBuilder().vehicleDriverAge(driverAge).build();
            }).toList();
        }

        String classification = getVehicleClassification(detail);
        final var selection = classification.equals("KART")
                ? "[KART]"
                : !coverTypeSelectionChoices.isEmpty()
                ? coverTypeSelectionChoices.toString()
                : "";
        var dataBuilder = detail.toBuilder()
                .vehicleClassification(classification)
                .coverTypeSelection(selection).namedDriverDetails(updatedDrivers);
        if (detail.underwritingDetails() == null) {
            dataBuilder.underwritingDetails(DataExtractionUtils.generateNewUnderwritingDetails());
        }
        if (detail.basisOfSettlement() == null || detail.basisOfSettlement().isEmpty()) {
            dataBuilder.basisOfSettlement("Agreed Value");
        }
        return dataBuilder.build();
    }

    private String getVehicleClassification(VehicleDetails detail) {
        if (detail == null) {
            return "";
        }

        if (!(detail.vehicleClassification() == null || detail.vehicleClassification().isEmpty())) {
            return detail.vehicleClassification();
        }

        String vehicleType = detail.vehicleType();
        String description = detail.vehicleDescription();
        Integer year = detail.vehicleYear();
        Boolean weightClass = detail.vehicleWeightClass();
        VehicleModificationDetails modDetails = detail.vehicleModificationDetails();
        BigDecimal sumInsured = detail.sumInsured();

        if ("Kart".equals(vehicleType)) {
            return "KART";
        }

        if (Boolean.TRUE.equals(weightClass)) {
            return (year != null && year > 1998) ? "MD_TRK" : "CLS_TRK";
        }

        if ("Pre 1950 style hotrod".equals(description)) {
            return "HRC";
        }
        if ("Replica or Kit Car / Motorcycle".equals(description)) {
            return "MOD";
        }

        if ("Racing, Rally or Offroad Vehicle".equals(description)) {
            if (year != null) {
                if (year < 1950) {
                    return "HRC";
                }
                if (year > 1999) {
                    return "MOD_MDN";
                }
            }
            return "MOD";
        }

        if ("Production Vehicle".equals(description)
                && modDetails != null
                && Boolean.TRUE.equals(modDetails.vehicleModsPerformance())) {
            if (year != null) {
                if (year < 1950) {
                    return "HRC";
                }
                if (year > 1999) {
                    return "MOD_MDN";
                }
            }
            return "MOD";
        }

        if (year != null) {
            if (year < 1950) {
                return "VVC";
            }
            if (year <= 1960) {
                return "C1";
            }
            if (year <= 1975) {
                return "C2";
            }
            if (year <= 1988) {
                return "C3";
            }
            if (year <= 1999) {
                return "C4";
            }
        }

        if (sumInsured != null && !sumInsured.equals(BigDecimal.ZERO)) {
            return (sumInsured.compareTo(new BigDecimal("60000")) >= 0) ? "PRS" : "ACO";
        }

        return "";
    }

    // ========== REFERENCES ==========
    // KEEP THIS SECTION AS A REFERENCE FOR FUTURE USE-CASE(S) & CHANGE INSTRUCTION MANIPULATION

    // private void updateVehicleAddChangeInstruction(AddChangeInstruction cI) {
    // 	List<Element> vehicleElements = DataExtractionUtils.extractVehicleExposureElements(cI.elements());
    // 	vehicleElements.stream()
    // 		.forEach(vehicleElement -> {
    // 			Map<String, Object> detail = (Map<String, Object>) vehicleElement.data().get("vehicleDetails");
    // 			// logger.info("VEHICLE DATA RAW -> " + detail);

    // 			Map<String, Object> vehicleModificationDetails =
    // 					(Map<String, Object>) detail.get("vehicleModificationDetails");
    // 			boolean hasPerformanceMods = vehicleModificationDetails != null
    // 					&& Boolean.TRUE.equals(vehicleModificationDetails.get("vehicleModsPerformance"));
    // 			Number num = (Number) detail.get("sumInsured");
    // 			BigDecimal sumInsured = num != null ? new BigDecimal(num.toString()) : null;

    // 			String vehicleClass = classifyVehicle(
    // 				(String) detail.get("vehicleType"),
    // 				(String) detail.get("vehicleDescription"),
    // 				(Integer) detail.get("vehicleYear"),
    // 				(Boolean) detail.get("vehicleWeightClass"),
    // 				sumInsured,
    // 				hasPerformanceMods
    // 			);
    // 			detail.put("vehicleClassification", vehicleClass);
    // 			// logger.info("VEHICLE CLASS UPDATED ---> " + detail);
    // 		});
    // }

}