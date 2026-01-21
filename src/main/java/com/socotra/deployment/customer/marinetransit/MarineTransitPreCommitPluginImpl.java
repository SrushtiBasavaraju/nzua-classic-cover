package com.socotra.deployment.customer.marinetransit;
import com.socotra.deployment.customer.*;
import com.socotra.coremodel.*;
import com.socotra.deployment.*;
import com.socotra.platform.tools.ULID;

import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MarineTransitPreCommitPluginImpl implements PreCommitPlugin {

    private static final Logger logger = LoggerFactory.getLogger(MarineTransitPreCommitPluginImpl.class);
	
	// ========== Marine Transit QUOTE Pre-Commit Logic ==========
	// NOTE: For whatever changes we need for quote, apply it to the Segment as well
	@Override
	public MarineTransitQuote preCommit(MarineTransitQuoteRequest request) {
		MarineTransitQuote quote = request.quote();
		ULID accountLocator = quote.accountLocator();
		Object accountObj = DataExtractionUtils.fetchAccount(accountLocator);
		List<MarineTransitVehicleExposureQuote> updatedVehicleExposures = getUpdatedQuoteVehicleExposures(quote);
		List<PartsAccessoriesLocationExposureQuote> updatedLocationExposures =
			DataExtractionUtils.fetchUpdatedCalculatedLocationExposureQuote(
				quote.partsAccessoriesLocationExposures().stream().toList()
			);
		// List<TrailerExposureQuote> updatedTrailerExposures =
		// 	DataExtractionUtils.fetchUpdatedTrailerExposureQuote(
		// 		quote.trailerExposures().stream().toList()
		// 	);
		BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(quote.element().elements());
		PolicyBrokerDetails brokerDetails = DataExtractionUtils.fetchUpdatedBrokerDetails(accountObj, quote.data().broker(), accountLocator);

		return quote.toBuilder()
			.data(
				quote.data().toBuilder()
					.totalSumInsured(totalSumInsured)
					.broker(brokerDetails)
					.build()
			)
			.marineTransitVehicleExposures(updatedVehicleExposures)
			.partsAccessoriesLocationExposures(updatedLocationExposures)
			// .trailerExposures(updatedTrailerExposures)
			.build();
	}

	// ========== Marine Transit SEGMENT Pre-Commit Logic ==========
	@Override
	public MarineTransitSegment preCommit(MarineTransitRequest request) {
		// DataExtractionUtils.logClassMethods(MarineTransitSegment.class);
		MarineTransitSegment segment = request.segment();
		ULID accountLocator = request.policy().accountLocator();
		Object accountObj = DataExtractionUtils.fetchAccount(accountLocator);
		List<MarineTransitVehicleExposurePolicy> updatedVehicleExposures = getUpdatedSegmentVehicleExposures(segment);
		List<PartsAccessoriesLocationExposurePolicy> updatedLocationExposures =
			DataExtractionUtils.fetchUpdatedCalculatedLocationExposurePolicy(
				segment.partsAccessoriesLocationExposures().stream().toList()
			);
		// List<TrailerExposurePolicy> updatedTrailerExposures =
		// 	DataExtractionUtils.fetchUpdatedTrailerExposurePolicy(
		// 		segment.trailerExposures().stream().toList()
		// 	);
		BigDecimal totalSumInsured = DataExtractionUtils.calculateQuoteTotalSumInsured(segment.element().elements());
		PolicyBrokerDetails brokerDetails = DataExtractionUtils.fetchUpdatedBrokerDetails(accountObj, segment.data().broker(), accountLocator);

		return segment.toBuilder()
			.data(
				segment.data().toBuilder()
					.totalSumInsured(totalSumInsured)
					.broker(brokerDetails)
					.build()
			)
			.marineTransitVehicleExposures(updatedVehicleExposures)
			.partsAccessoriesLocationExposures(updatedLocationExposures)
			// .trailerExposures(updatedTrailerExposures)
			.build();
	}

	// ========== PRIVATE FUNCTIONS ==========

	// NOTE: For whatever changes we need for quote, apply it to the Segment as well
	// Quote Implementation
	private List<MarineTransitVehicleExposureQuote> getUpdatedQuoteVehicleExposures(MarineTransitQuote quote) {
		return quote.marineTransitVehicleExposures().stream()
			.map(vehicleExposure -> {
				VehicleDetails originalDetails = vehicleExposure.data().vehicleDetails();
				VehicleDetails modifiedVehicleDetails = getModifiedVehicleDetails(originalDetails);
				var dataBuilder = vehicleExposure.data().toBuilder()
					.vehicleDetails(modifiedVehicleDetails);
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
	private List<MarineTransitVehicleExposurePolicy> getUpdatedSegmentVehicleExposures(MarineTransitSegment segment) {
		return segment.marineTransitVehicleExposures().stream()
			.map(vehicleExposure -> {
				VehicleDetails originalDetails = vehicleExposure.data().vehicleDetails();
				VehicleDetails modifiedVehicleDetails = getModifiedVehicleDetails(originalDetails);
				var dataBuilder = vehicleExposure.data().toBuilder()
					.vehicleDetails(modifiedVehicleDetails);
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
		if (detail.underwritingDetails() == null) {
			detail = detail.toBuilder()
				.underwritingDetails(DataExtractionUtils.generateNewUnderwritingDetails())
				.build();
		}
		return detail;
	}
}
