package com.socotra.deployment.customer.motorcyclecover;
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

public class MotorcyclePreCommitPluginImpl implements PreCommitPlugin {

	private final Clock clock;
	private static final String LOG_REQ = "=== Precommit request --> \n";
	private static final String LOG_RESP = "=== Precommit response --> \n";
	private static final Logger logger = LoggerFactory.getLogger(MotorcyclePreCommitPluginImpl.class);
	private final TableLookUpUtils tableLookUpUtils;
	private final ResourceSelectorFactory resourceSelectorFactory = ResourceSelectorFactory.getInstance();

	public MotorcyclePreCommitPluginImpl(Clock clock) {
		this.clock = clock;
		this.tableLookUpUtils = new TableLookUpUtils(resourceSelectorFactory);
	}

	public MotorcyclePreCommitPluginImpl(Clock clock, TableLookUpUtils tableUtils) {
		this.clock = clock;
		this.tableLookUpUtils = tableUtils;

	}

	public MotorcyclePreCommitPluginImpl() {
		this(Clock.systemDefaultZone());
	}

	// ========== Motorcycle QUOTE Pre-Commit Logic ==========
	// NOTE: For whatever changes we need for quote, apply it to the Segment as well
	@Override
	public MotorcycleCoverQuote preCommit(MotorcycleCoverQuoteRequest request) {
		MotorcycleCoverQuote quote = request.quote();
		ULID accountLocator = quote.accountLocator();
		Object accountObj = DataExtractionUtils.fetchAccount(accountLocator);
		BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(quote.element().elements());
		List<MotorcycleVehicleExposureQuote> updatedVehicleExposures = getUpdatedQuoteVehicleExposures(quote);
		List<PartsAccessoriesLocationExposureQuote> updatedLocationExposures
				= DataExtractionUtils.fetchUpdatedCalculatedLocationExposureQuote(
				quote.partsAccessoriesLocationExposures().stream().toList()
		);
		List<TrailerExposureQuote> updatedTrailerExposures
				= DataExtractionUtils.fetchUpdatedTrailerExposureQuote(
				quote.trailerExposures().stream().toList()
		);
		RoadsideAssistanceExposureQuote updatedRoadsideAssistanceExposure = null;
		List<Element> elements = DataExtractionUtils.extractVehicleExposureElements(quote.element().elements());
		List<CustomCoverageTerm> generatedStandardTerms = CoverageTermUtils.generateStandardCoverageTerms(quote.element().elements());
		PolicyBrokerDetails brokerDetails = DataExtractionUtils.fetchUpdatedBrokerDetails(accountObj, quote.data().broker(), accountLocator);
		if (quote.roadsideAssistanceExposure() != null && quote.roadsideAssistanceExposure().data() != null) {
			updatedRoadsideAssistanceExposure
					= DataExtractionUtils.fetchUpdatedRoadsideAssistanceExposureQuote(quote.roadsideAssistanceExposure());
		}

		Instant startTime = DataExtractionUtils.setTo4PM(quote.startTime().orElseThrow());
		Instant endTime = DataExtractionUtils.setTo4PM(quote.endTime().orElseThrow());

		MotorcycleCoverQuote updatedQuote = quote.toBuilder()
				.data(
						quote.data().toBuilder()
								.totalSumInsured(totalSumInsured)
								.standardCoverageTerms(generatedStandardTerms)
								.broker(brokerDetails)
								.build()
				)
				.motorcycleVehicleExposures(updatedVehicleExposures)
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

	// ========== Motorcycle SEGMENT Pre-Commit Logic ==========
	@Override
	public MotorcycleCoverSegment preCommit(MotorcycleCoverRequest request) {
		// DataExtractionUtils.logClassMethods(MotorcycleCoverSegment.class);
		MotorcycleCoverSegment segment = request.segment();
		ULID accountLocator = request.policy().accountLocator();
		Object accountObj = DataExtractionUtils.fetchAccount(accountLocator);
		List<Element> elements = DataExtractionUtils.extractVehicleExposureElements(segment.element().elements());
		BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(segment.element().elements());
		List<MotorcycleVehicleExposurePolicy> updatedVehicleExposures = getUpdatedSegmentVehicleExposures(segment);
		List<PartsAccessoriesLocationExposurePolicy> updatedLocationExposures
				= DataExtractionUtils.fetchUpdatedCalculatedLocationExposurePolicy(
				segment.partsAccessoriesLocationExposures().stream().toList()
		);
		List<TrailerExposurePolicy> updatedTrailerExposures
				= DataExtractionUtils.fetchUpdatedTrailerExposurePolicy(
				segment.trailerExposures().stream().toList()
		);
		RoadsideAssistanceExposurePolicy updatedRoadsideAssistanceExposure = null;
		if (segment.roadsideAssistanceExposure() != null && segment.roadsideAssistanceExposure().data() != null) {
			updatedRoadsideAssistanceExposure
					= DataExtractionUtils.fetchUpdatedRoadsideAssistanceExposurePolicy(segment.roadsideAssistanceExposure());
		}
		List<CustomCoverageTerm> generatedStandardTerms = CoverageTermUtils.generateStandardCoverageTerms(segment.element().elements());
		PolicyBrokerDetails brokerDetails = DataExtractionUtils.fetchUpdatedBrokerDetails(accountObj, segment.data().broker(), accountLocator);

		Instant startTime = DataExtractionUtils.setTo4PM(segment.startTime());
		Instant endTime = DataExtractionUtils.setTo4PM(segment.endTime());

		MotorcycleCoverSegment updatedSegment = segment.toBuilder()
				.data(
						segment.data().toBuilder()
								.totalSumInsured(totalSumInsured)
								.standardCoverageTerms(generatedStandardTerms)
								.broker(brokerDetails)
								.build()
				)
				.startTime(startTime)
				.endTime(endTime)
				.motorcycleVehicleExposures(updatedVehicleExposures)
				.partsAccessoriesLocationExposures(updatedLocationExposures)
				.trailerExposures(updatedTrailerExposures)
				.roadsideAssistanceExposure(updatedRoadsideAssistanceExposure)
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

	// ========== Motorcycle TRANSACTION Pre-Commit Logic ==========

	@Override
	public PreCommitTransactionResponse preCommit(MotorcycleCoverTransactionRequest request) {
		logger.info(LOG_REQ + request.transaction());
		DataExtractionUtils.logClassMethods(MotorcycleCoverTransactionRequest.class);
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
	private List<MotorcycleVehicleExposureQuote> getUpdatedQuoteVehicleExposures(MotorcycleCoverQuote quote) {
		return quote.motorcycleVehicleExposures().stream()
				.map(vehicleExposure -> {
					VehicleDetails originalDetails = vehicleExposure.data().vehicleDetails();
					VehicleDetails modifiedVehicleDetails = getModifiedVehicleDetails(originalDetails);
					var dataBuilder = vehicleExposure.data().toBuilder()
							.vehicleDetails(modifiedVehicleDetails)
							.insurerShortName(tableLookUpUtils.getInsurerShortName().MOTORCYCLE_COVER()); // Class: ShortCodeVariables tableLookUpUtils.getInsurerShortName()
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
	private List<MotorcycleVehicleExposurePolicy> getUpdatedSegmentVehicleExposures(MotorcycleCoverSegment segment) {
		return segment.motorcycleVehicleExposures().stream()
				.map(vehicleExposure -> {
					VehicleDetails originalDetails = vehicleExposure.data().vehicleDetails();
					VehicleDetails modifiedVehicleDetails = getModifiedVehicleDetails(originalDetails);
					var dataBuilder = vehicleExposure.data().toBuilder()
							.vehicleDetails(modifiedVehicleDetails)
							.insurerShortName(tableLookUpUtils.getInsurerShortName().MOTORCYCLE_COVER()); // Class: ShortCodeVariables tableLookUpUtils.getInsurerShortName()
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
		ArrayList<String> coverTypeSelectionChoices = new ArrayList<String>();
		if (detail.vehicleDescription() != null && !detail.vehicleDescription().isEmpty()) {
			if (!detail.vehicleDescription().equals("Racing, Rally or Offroad Vehicle")) {
				Collections.addAll(
						coverTypeSelectionChoices,
						"FCC (Full Comprehensive Cover)",
						"TPF&T (Third Party Fire & Theft)",
						"TPO (Third Party Only)",
						"RLU (Restoration & Laid Up Cover)"
				);
			} else {
				Collections.addAll(
						coverTypeSelectionChoices,
						detail.vehicleRacingSubClassification() != null
								&& !detail.vehicleRacingSubClassification().isEmpty()
								&& !detail.vehicleRacingSubClassification().equals("Off Road")
								? "DCC (Dedicated Competition Cover)"
								: "ORM (Off Road Motorcycle)"
				);
			}
		}

		List<NamedDriverDetails> drivers = detail.namedDriverDetails();
		List<NamedDriverDetails> updatedDrivers = null;
		if (drivers != null && !drivers.isEmpty()) {
			updatedDrivers = drivers.stream()
					.map(driver -> {
						LocalDate driverDOB = driver.vehicleDriverDOB();
						int driverAge = Period.between(driverDOB, (LocalDate.now(clock))).getYears();
						return driver.toBuilder()
								.vehicleDriverAge(driverAge)
								.build();
					})
					.toList();
		}

		String vehicleClassification = getVehicleClassification(detail);
		detail = detail.toBuilder()
				.vehicleClassification(vehicleClassification)
				.coverTypeSelection(
						!coverTypeSelectionChoices.isEmpty()
								? coverTypeSelectionChoices.toString()
								: ""
				)
				.namedDriverDetails(updatedDrivers)
				.build();
		if (detail.underwritingDetails() == null) {
			detail = detail.toBuilder()
					.underwritingDetails(DataExtractionUtils.generateNewUnderwritingDetails())
					.build();
		}
		if (detail.basisOfSettlement() == null || detail.basisOfSettlement().isEmpty()) {
			if (detail.vehicleYear() != null) {
				int age = LocalDate.now().getYear() - detail.vehicleYear();

				if (age >= 26) {
					detail = detail.toBuilder()
							.basisOfSettlement("Agreed Value")
							.build();
				} else {
					detail = detail.toBuilder()
							.basisOfSettlement("Market Value")
							.build();
				}
			}
		}

		if (detail.vehicleYear() != null) {
			int age = LocalDate.now().getYear() - detail.vehicleYear();

			if (age >= 26) {
				detail = detail.toBuilder()
						.theftExcess(BigDecimal.valueOf(100))
						.build();
			} else {
				detail = detail.toBuilder()
						.theftExcess(BigDecimal.valueOf(250))
						.build();
			}
		}


		return detail;
	}

	private String getVehicleClassification(VehicleDetails detail) {
		return detail.vehicleYear() != null
				? (detail.vehicleYear() < 2000 ? "MCCM" : "MCM")
				: "";
	}

}
