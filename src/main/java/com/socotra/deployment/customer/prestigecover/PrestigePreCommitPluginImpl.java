package com.socotra.deployment.customer.prestigecover;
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
import java.util.Collections;
import java.util.List;
import com.socotra.platform.tools.ULID;

public class PrestigePreCommitPluginImpl implements PreCommitPlugin {

	private final Clock clock;
	private static final String LOG_REQ = "=== Precommit request --> \n";
	private static final String LOG_RESP = "=== Precommit response --> \n";
	private static final Logger logger = LoggerFactory.getLogger(PrestigePreCommitPluginImpl.class);
	private final TableLookUpUtils tableLookUpUtils;
	private final ResourceSelectorFactory resourceSelectorFactory = ResourceSelectorFactory.getInstance();

	public PrestigePreCommitPluginImpl(Clock clock) {
		this.clock = clock;
		this.tableLookUpUtils = new TableLookUpUtils(resourceSelectorFactory);

	}

	public PrestigePreCommitPluginImpl(Clock clock, TableLookUpUtils tableLookUpUtils) {
		this.clock = clock;
		this.tableLookUpUtils = tableLookUpUtils;

	}

	public PrestigePreCommitPluginImpl() {
		this(Clock.systemDefaultZone());
	}

	// ========== Prestige QUOTE Pre-Commit Logic ==========
	// NOTE: For whatever changes we need for quote, apply it to the Segment as well
	@Override
	public PrestigeCoverQuote preCommit(PrestigeCoverQuoteRequest request) {
		PrestigeCoverQuote quote = request.quote();
		ULID accountLocator = quote.accountLocator();
        Object accountObj = DataExtractionUtils.fetchAccount(accountLocator);
		BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(quote.element().elements());
		List<Element> elements = DataExtractionUtils.extractVehicleExposureElements(quote.element().elements());

		List<PrestigeVehicleExposureQuote> updatedVehicleExposures = getUpdatedQuoteVehicleExposures(quote);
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

		PrestigeCoverQuote updatedQuote = quote.toBuilder()
				.data(
						quote.data().toBuilder()
								.totalSumInsured(totalSumInsured)
								.standardCoverageTerms(generatedStandardTerms)
								.broker(brokerDetails)
								.build()
				)
				.prestigeVehicleExposures(updatedVehicleExposures)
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

	// ========== Prestige SEGMENT Pre-Commit Logic ==========
	@Override
	public PrestigeCoverSegment preCommit(PrestigeCoverRequest request) {
		// DataExtractionUtils.logClassMethods(PrestigeCoverSegment.class);
		PrestigeCoverSegment segment = request.segment();
		ULID accountLocator = request.policy().accountLocator();
		Object accountObj = DataExtractionUtils.fetchAccount(accountLocator);
		BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(segment.element().elements());
		List<Element> elements = DataExtractionUtils.extractVehicleExposureElements(segment.element().elements());
		List<PrestigeVehicleExposurePolicy> updatedVehicleExposures = getUpdatedSegmentVehicleExposures(segment);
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

		PrestigeCoverSegment updatedSegment = segment.toBuilder()
				.data(
						segment.data().toBuilder()
								.totalSumInsured(totalSumInsured)
								.standardCoverageTerms(generatedStandardTerms)
								.broker(brokerDetails)
								.build()
				)
				.prestigeVehicleExposures(updatedVehicleExposures)
				.partsAccessoriesLocationExposures(updatedLocationExposures)
				.trailerExposures(updatedTrailerExposures)
				.roadsideAssistanceExposure(updatedRoadsideAssistanceExposure)
				.startTime(startTime)
				.endTime(endTime)
				.build();

		// Evaluate authorityLevel only after the data has been adjusted and calculated
		String authorityLevel = UnderwritingRulesUtils.evaluateAuthorityLevel(updatedSegment, totalSumInsured, elements);
		return updatedSegment.toBuilder()
				.data(
						updatedSegment.data().toBuilder()
								.underwritingAuthorityLevel(authorityLevel)
								.build()
				)
				.build();
	}

	// ========== Prestige TRANSACTION Pre-Commit Logic ==========
	@Override
	public PreCommitTransactionResponse preCommit(PrestigeCoverTransactionRequest request) {
		logger.info(LOG_REQ + request.transaction());
		DataExtractionUtils.logClassMethods(PrestigeCoverTransactionRequest.class);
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
	private List<PrestigeVehicleExposureQuote> getUpdatedQuoteVehicleExposures(PrestigeCoverQuote quote) {
		return quote.prestigeVehicleExposures().stream()
				.map(vehicleExposure -> {
					VehicleDetails originalDetails = vehicleExposure.data().vehicleDetails();
					VehicleDetails modifiedVehicleDetails = getModifiedVehicleDetails(originalDetails);
					var dataBuilder = vehicleExposure.data().toBuilder()
							.vehicleDetails(modifiedVehicleDetails)
							.insurerShortName(tableLookUpUtils.getInsurerShortName().PRESTIGE_COVER()); // Class: ShortCodeVariables tableLookUpUtils.getInsurerShortName()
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
	private List<PrestigeVehicleExposurePolicy> getUpdatedSegmentVehicleExposures(PrestigeCoverSegment segment) {
		return segment.prestigeVehicleExposures().stream()
				.map(vehicleExposure -> {
					VehicleDetails originalDetails = vehicleExposure.data().vehicleDetails();
					VehicleDetails modifiedVehicleDetails = getModifiedVehicleDetails(originalDetails);
					var dataBuilder = vehicleExposure.data().toBuilder()
							.vehicleDetails(modifiedVehicleDetails)
							.insurerShortName(tableLookUpUtils.getInsurerShortName().PRESTIGE_COVER()); // Class: ShortCodeVariables tableLookUpUtils.getInsurerShortName()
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

	private VehicleDetails getModifiedVehicleDetails(VehicleDetails detail) {
		if (detail == null) {
			return null;
		}
		List<String> coverTypeSelection = Collections.emptyList();
		String classification = getVehicleClassification(detail);

		// if ("PRS".equals(classification) || "ACO".equals(classification)) {
		// 	coverTypeSelection = List.of(
		// 			"FCC (Full Comprehensive Cover)",
		// 			"TPO (Third Party Only)",
		// 			"RLU (Restoration & Laid Up Cover)"
		// 	);
		// }

		coverTypeSelection = List.of(
				"FCC (Full Comprehensive Cover)",
				"TPO (Third Party Only)",
				"RLU (Restoration & Laid Up Cover)",
				"RRC (Road Race Rally Cover)",
				"DCC (Dedicated Competition Cover)"
		);

		List<NamedDriverDetails> drivers = detail.namedDriverDetails();
		List<NamedDriverDetails> updatedDrivers = null;
		if (drivers != null && !drivers.isEmpty()) {
			updatedDrivers = drivers.stream().map(driver -> {
				LocalDate driverDOB = driver.vehicleDriverDOB();
				int driverAge = Period.between(driverDOB, (LocalDate.now(clock))).getYears();
				return driver.toBuilder().vehicleDriverAge(driverAge).build();
			}).toList();
		}

		detail = detail.toBuilder()
				.vehicleClassification(classification)
				.coverTypeSelection(
						!coverTypeSelection.isEmpty()
								? coverTypeSelection.toString()
								: ""
				).namedDriverDetails(updatedDrivers)
				.build();
		if (detail.underwritingDetails() == null) {
			detail = detail.toBuilder()
					.underwritingDetails(DataExtractionUtils.generateNewUnderwritingDetails())
					.build();
		}
		if (detail.basisOfSettlement() == null || detail.basisOfSettlement().isEmpty()) {
			detail = detail.toBuilder().basisOfSettlement("Agreed Value").build();
		}
		return detail;
	}

	private String getVehicleClassification(VehicleDetails detail) {
		if (detail == null) {
			return "";
		}

		if (!(detail.vehicleClassification() == null || detail.vehicleClassification().isEmpty())) {
			return detail.vehicleClassification();
		}

		BigDecimal sumInsured = detail.sumInsured();
		if (sumInsured != null) {
			boolean isSumInsuredOver60K = sumInsured.compareTo(new BigDecimal("60000")) >= 0;
			return isSumInsuredOver60K ? "PRS" : "ACO";
		}

		return "";
	}
}
