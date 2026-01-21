package com.socotra.deployment.customer;
import com.socotra.coremodel.*;
import com.socotra.deployment.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.Period;
import java.util.Collection;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

public class CoverageTermUtils {

    private CoverageTermUtils() {}
    private static final Logger logger = LoggerFactory.getLogger(CoverageTermUtils.class);

	private enum CustomCoverageTermEnum {
		cc_partsAvailabilityLimit("Parts Availability Limit", "Limit $2,500 for any individual part, $10,000 in total for all claims resulting from one event"),
		motorcycle_partsAvailabilityLimit("Parts Availability Limit", "Limit $2,500 for any individual part, $10,000 in total for all claims resulting from one event"),
		cc_accessoriesLimit("Accessories Limit", "(Classic) Limit $1,500"),
		pc_accessoriesLimit("Accessories Limit", "(Prestige) Limit $5,000"),
		motorcycle_accessoriesLimit("Accessories Limit", "(Motorcycle) Limit $1,500"),
		cc_forestRuralFiresLimit("Forest Rural Fires Limit", "Limit $1,000,000"),
		motorcycle_forestRuralFiresLimit("Forest Rural Fires Limit", "Limit $1,000,000"),
		cc_vehicleSparePartsLimit("Vehicle Spare Parts Limit", "Limit $5,000 (Motorcycle Limit $2,500). Excess $250 each and every claim"),
		motorcycle_vehicleSparePartsLimit("Vehicle Spare Parts Limit", "Limit $2,500. Excess $250 each and every claim"),
		cc_trailersLimit("Trailers Limit", "(Classic) Limit $5,000 for any one event. Excess $100 each and every claim"),
		pc_trailersLimit("Trailers Limit", "(Prestige) Limit $5,000 in policy period, Excess $100"),
		motorcycle_trailersLimit("Trailers Limit", "(Motorcycle) Limit $5,000 for any one event. Excess $100 each and every claim"),
		cc_vehicleChangeLimit("Vehicle Change Limit", "Advised within 30 days after buying replacement, limit $75,000"),
		motorcycle_vehicleChangeLimit("Vehicle Change Limit", "Advised within 30 days after buying replacement, limit $75,000"),
		cc_cleaningValetCostsLimit("Cleaning Valet Costs Limit", "(Classic) Limit $250"),
		pc_cleaningValetCosts("Cleaning Valet Costs Limit", "(Prestige) Limit $500, nil excess"),
		motorcycle_cleaningValetCostsLimit("Cleaning Valet Costs Limit", "(Motorcycle) Limit $250"),
		cc_keysAndLocksLimit("Keys and Locks Limit", "(Classic) Limit $1,000 for any one event"),
		pc_keysAndLocksLimit("Keys and Locks Limit", "(Prestige) Limit $5,000, Excess $250"),
		motorcycle_keysAndLocksLimit("Keys and Locks Limit", "(Motorcycle) Limit $1,000 for any one event in which stolen or believed to be duplicated."),
		cc_emergencyCostsLimit("Emergency Costs Limit", "(Classic) Limit $500"),
		motorcycle_emergencyCostsLimit("Emergency Costs Limit", "(Motorcycle) Limit $500"),
		cc_newCarOptionLimit("New Car Option Limit", "(Classic) Less than 12 months old and less than 15,000 kilometers"),
		motorcycle_newCarOptionLimit("New Car Option Limit", "(Motorcycle) Less than 12 months old and less than 15,000 kilometers"),
		cc_personalInjuryLimit("Personal Injury Limit", "(Classic) $5,000 per person, $15,000 any one event"),
		motorcycle_personalInjuryLimit("Personal Injury Limit", "(Motorcycle) $5,000 per person, $15,000 any one event"),
		cc_salvageLimit("Salvage Limit", "(Classic) First Rights to Salvage - Included please refer to policy wording"),
		motorcycle_salvageLimit("Salvage Limit", "(Motorcycle) First Rights to Salvage - Included please refer to policy wording"),
		cc_glassExtensionLimit("Glass Extension Limit", "(Classic) Included, no excess - please refer to policy wording"),
		motorcycle_glassExtensionLimit("Glass Extension Limit", "(Motorcycle) Included, no excess - please refer to policy wording"),
		pc_alternativeTransportLimit("Alternative Transport Limit", "Limit $7,500, Excess $500"),
		pc_bodilyInjuryLimit("Bodily Injury Limit", "Limit $1,000,000 for any event, nil excess where Full Cover is selected"),
		pc_completionOfJourneyCostsLimit("Completion of Journey Costs Limit", "Limit $7,500 all events in policy period"),
		pc_courtesyVehicleLimit("Courtest Vehicle Limit", "Included - refer to Policy Wording"),
		pc_deathByAccidentLimit("Death by Accident Limit", "Limit $10,000 (within 90 days of accident) total in policy period"),
		pc_dieselExhaustFluidLimit("Diesel Exhaust Fluid Limit", "Limit $10,000 total in the policy period, Excess $500 or the Section One Insured Vehicle, whichever is the greater"),
		pc_disablementLimit("Disablement Limit", "Limit $10,000 total in the policy period"),
		pc_emergencyAccomodationLimit("Emergency Accomodation Limit", "Limit Reasonable Costs for overnight accommodation"),
		pc_emergencyRepairsLimit("Emergency Repairs Limit", "Reasonable Costs to make vehicle roadworthy to enable completion of the journey"),
		pc_excessProtectionLimit("Excess Protection Limit", "Included - refer to policy wording"),
		pc_hiredVehiclesLimit("Hired Vehicles Limit", "Included - refer to Policy Wording"),
		pc_inabilityToDriveLimit("Inability to Drive Limit", "Limit $2,000 for costs incurred in a maximum period of 12 months from the date of your accepted claim"),
		pc_invalidationLimit("Invalidation Limit", "Included - refer to Policy Wording"),
		pc_leasedVehicleLimit("Leased Vehicle Limit", "Included - refer to Policy Wording"),
		pc_medicalExpensesLimit("Medical Expenses Limit", "Limit $750"),
		pc_newReplacementVehicleLimit("New Replacement Vehicle Limit", "Included - refer to Policy Wording"),
		pc_partsAndEquipmentLimit("Parts and Equipment Limit", "Limit $6,000 in total per item and per event, Excess $250"),
		pc_partsObtainedOverseasLimit("Parts Obtained Oversease Limit", "Limit $2,500 for each part, Limit $10,000 in total for one event"),
		pc_propertyDamage("Property Damage Limit", "Limit $20,000,000 for any event, nil excess where Full Cover is selected"),
		pc_registrationAndRoadUserChargesLimit("Registration and Road User Charges Limit", "Limit $300,000, notification required within 30 days of purchase"),
		pc_replacementAndAdditionalVehiclesLimit("Replacement and Additional Vehicles Limit", "Included - refer to Policy Wording"),
		pc_roadClearingCostsLimit("Road Clearing Costs Limit", "Reasonable Costs"),
		pc_traumaCoverLimit("Trauma Cover Limit", "Limit $2,000 per event"),
		pc_windowsLimit("Window Limit", "Included - refer to Policy Wording"),
		pc_protectionAgainstUninsuredDriversLimit("Protection Against Uninsured Drivers Limit", "Limit $3,000"),
		risk_windscreen500Limit("Windscreen excess ($500)", "An excess of $500 of your sum insured applies for all windscreen replacements over $3,000.00 (GST inclusive)"),
		risk_windscreen750Limit("Windscreen excess ($750)", "An excess of $750 of your sum insured applies for all windscreen replacements over $3,000.00 (GST inclusive)"),
		risk_windscreen1000Limit("Windscreen excess ($1,000)", "An excess of $1,000 of your sum insured applies for all windscreen replacements over $3,000.00 (GST inclusive)"),
		risk_windscreen1250Limit("Windscreen excess ($1,250)", "An excess of $1,250 of your sum insured applies for all windscreen replacements over $3,000.00 (GST inclusive)"),
		risk_windscreen1500Limit("Windscreen excess ($1,500)", "An excess of $1,500 of your sum insured applies for all windscreen replacements over $3,000.00 (GST inclusive)"),
		risk_windscreen1750Limit("Windscreen excess ($1,750)", "An excess of $1,750 of your sum insured applies for all windscreen replacements over $3,000.00 (GST inclusive)"),
		risk_windscreen2000Limit("Windscreen excess ($2,000)", "An excess of $2,000 of your sum insured applies for all windscreen replacements over $3,000.00 (GST inclusive)"),
		risk_notGaraged1Limit("Not garaged 1%", "Vehicle must be suitably garaged and secured when not in use; or if your vehicle is parked off-street and not garaged, an additional excess of 1% of your Sum Insured (minimum $500) will apply for all theft or malicious damage claims for the vehicle whilst at the disclosed address."),
		risk_notGaraged2Limit("Not garaged 2%", "Vehicle must be suitably garaged and secured when not in use; or if your vehicle is parked off-street and not garaged, an additional excess of 2% of your Sum Insured (minimum $500) will apply for all theft or malicious damage claims for the vehicle whilst at the disclosed address."),
		risk_notGaraged3Limit("Not garaged 3%", "Vehicle must be suitably garaged and secured when not in use; or if your vehicle is parked off-street and not garaged, an additional excess of 3% of your Sum Insured (minimum $500) will apply for all theft or malicious damage claims for the vehicle whilst at the disclosed address."),
		risk_clause20Limit("20% Clause", "The maximum amount we will pay will be the agreed value shown under the sum insured on the schedule, unless it is found to be more than 20% above the market value, in which case we will only pay the market value."),
		risk_clause20ValuationLimit("20% Clause – Valuation required", "The following additional term will apply to your policy until an independent valuation is received. The maximum amount we will pay will be the agreed value shown under the sum insured on the schedule, unless it is found to be more than 20% above the market value, in which case we will only pay the market value."),
		risk_clause20PhotosLimit("20% Clause – Photos required", "The following additional term will apply to your policy until photos are received (an independent valuation may be required once photos have been reviewed). The maximum amount we will pay will be the agreed value shown under the sum insured on the schedule, unless it is found to be more than 20% above the market value, in which case we will only pay the market value."),
		risk_namedDriversOnly("Named drivers only", "This vehicle is restricted to named authorised drivers only.");

		private final String title;
		private final String label;
		CustomCoverageTermEnum(String title, String label) {
			this.title = title;
			this.label = label;
		}
		public String getTitle() { return title; }
		public String getLabel() { return label; }
		public static Optional<CustomCoverageTermEnum> fromTag(String tag) {
            try {
                return Optional.of(CustomCoverageTermEnum.valueOf(tag));
            } catch (IllegalArgumentException e) {
                return Optional.empty();
            }
        }
	}

	public static List<CustomCoverageTerm> generateStandardCoverageTerms(Collection<Element> quoteElements) {
		List<Element> elements = new ArrayList<>(quoteElements);
		List<String> coverageTermTags = new ArrayList<>();
		List<CustomCoverageTerm> coverageTerms = new ArrayList<>();

		for (Element vehicleExposureElement : elements) {
			List<Element> mainCoverageElements = new ArrayList<>(vehicleExposureElement.elements());
			for (Element mainCoverageElement : mainCoverageElements) {
				coverageTermTags.addAll(getCoverageTermTags(mainCoverageElement.type()));
			}
		}
		coverageTermTags.stream().distinct().forEach(coverageTermTag -> {
			coverageTerms.add(getCoverageTermObject(coverageTermTag, "Standard", true));
		});
		// Keep for debugging:
		// logger.info("COVERAGE TERMS TAGS --> " + coverageTermTags.size() + " : " + coverageTermTags);
		// logger.info("COVERAGE TERMS --> " + coverageTerms.size() + " : " + coverageTerms);
		return coverageTerms;
	}

	public static AggregatedAdditionalTerms generateAdditionalCoverageTerms(String exposureType) {
		// logger.info("EXPOSURE TYPE -- ADDITIONAL --- " + vehicleExposureType);
		var termsBuilder = new AggregatedAdditionalTerms.AggregatedAdditionalTermsBuilder();
		List<String> ADD_TERM_CATEGORIES = new ArrayList<>(
			List.of("windscreen", "notGaraged", "misc")
		);
		List<CustomCoverageTerm> windscreenTerms = new ArrayList<>();
		List<CustomCoverageTerm> notGaragedTerms = new ArrayList<>();
		List<CustomCoverageTerm> miscTerms = new ArrayList<>();
		ADD_TERM_CATEGORIES.stream().forEach(CATEGORY -> {
			List<String> termTags = new ArrayList<>();
			termTags.addAll(getAdditionalTermTags(exposureType, CATEGORY));
			termTags.stream().distinct().forEach(termTag -> {
				if (CATEGORY.equals("windscreen")) {
					windscreenTerms.add(getCoverageTermObject(termTag, "Additional", false));
				}
				if (CATEGORY.equals("notGaraged")) {
					notGaragedTerms.add(getCoverageTermObject(termTag, "Additional", false));
				}
				if (CATEGORY.equals("misc")) {
					miscTerms.add(getCoverageTermObject(termTag, "Additional", false));
				}
			});
			// Keep for debugging:
			// logger.info("ADDITIONAL TERMS TAGS --> " + CATEGORY + " = " + termTags.size() + " : " + termTags);
			// logger.info("ADDITIONAL TERMS --> " + CATEGORY + " = " + windscreenTerms.size() + " : " + windscreenTerms);
			// logger.info("ADDITIONAL TERMS --> " + CATEGORY + " = " + notGaragedTerms.size() + " : " + notGaragedTerms);
			// logger.info("ADDITIONAL TERMS --> " + CATEGORY + " = " + miscTerms.size() + " : " + miscTerms);
		});
		return termsBuilder
			.windscreenTerms(windscreenTerms)
			.notGaragedTerms(notGaragedTerms)
			.miscTerms(miscTerms)
			.build();
	}

	// ========== PRIVATE FUNCTIONS ==========
	private static List<String> getCoverageTermTags(String mainCoverageType) {
		// Keep for debugging: logger.info("MAIN COVERAGE TYPE --> " + mainCoverageType);
		List<String> termTags = new ArrayList<>();
		switch (mainCoverageType) {
			case "ClassicFullCoverPolicy":
			case "ClassicFullCoverQuote":
				termTags = List.of(
					"cc_partsAvailabilityLimit",
					"cc_accessoriesLimit",
					"cc_forestRuralFiresLimit",
					"cc_vehicleSparePartsLimit",
					"cc_trailersLimit",
					"cc_vehicleChangeLimit",
					"cc_cleaningValetCostsLimit",
					"cc_keysAndLocksLimit",
					"cc_emergencyCostsLimit",
					"cc_newCarOptionLimit",
					"cc_personalInjuryLimit",
					"cc_salvageLimit",
					"cc_glassExtensionLimit"
				);
				break;
			case "CCTPOPolicy":
			case "CCTPOQuote":
			case "TPFTPolicy":
			case "TPFTQuote":
				termTags = List.of(
					"cc_partsAvailabilityLimit",
					"cc_accessoriesLimit",
					"cc_forestRuralFiresLimit",
					"cc_salvageLimit"
				);
				break;
			case "KartCoverPolicy":
			case "KartCoverQuote":
			case "CCRoadRaceRallyPolicy":
			case "CCRoadRaceRallyQuote":
			case "CCDedicatedCompetitionCoverPolicy":
			case "CCDedicatedCompetitionCoverQuote":
				termTags = List.of(
					"cc_partsAvailabilityLimit",
					"cc_accessoriesLimit",
					"cc_forestRuralFiresLimit",
					"cc_vehicleSparePartsLimit",
					"cc_trailersLimit",
					"cc_salvageLimit"
				);
				break;
			case "PrestigeFullCoverPolicy":
			case "PrestigeFullCoverQuote":
				termTags = List.of(
					"pc_accessoriesLimit",
					"pc_alternativeTransportLimit",
					"pc_bodilyInjuryLimit",
					"pc_cleaningValetCosts",
					"pc_completionOfJourneyCostsLimit",
					"pc_courtesyVehicleLimit",
					"pc_deathByAccidentLimit",
					"pc_dieselExhaustFluidLimit",
					"pc_disablementLimit",
					"pc_emergencyAccomodationLimit",
					"pc_emergencyRepairsLimit",
					"pc_excessProtectionLimit",
					"pc_hiredVehiclesLimit",
					"pc_inabilityToDriveLimit",
					"pc_invalidationLimit",
					"pc_keysAndLocksLimit",
					"pc_leasedVehicleLimit",
					"pc_medicalExpensesLimit",
					"pc_newReplacementVehicleLimit",
					"pc_partsAndEquipmentLimit",
					"pc_partsObtainedOverseasLimit",
					"pc_propertyDamage",
					"pc_registrationAndRoadUserChargesLimit",
					"pc_replacementAndAdditionalVehiclesLimit",
					"pc_roadClearingCostsLimit",
					"pc_trailersLimit",
					"pc_traumaCoverLimit",
					"pc_windowsLimit"
				);
				break;
			case "PCTPOPolicy":
			case "PCTPOQuote":
				termTags = List.of(
					"pc_roadClearingCostsLimit",
					"pc_protectionAgainstUninsuredDriversLimit",
					"pc_propertyDamage",
					"pc_bodilyInjuryLimit",
					"pc_hiredVehiclesLimit",
					"pc_courtesyVehicleLimit",
					"pc_invalidationLimit"
				);
				break;
			case "MotorFullCoverPolicy":
			case "MotorFullCoverQuote":
				termTags = List.of(
					"motorcycle_partsAvailabilityLimit",
					"motorcycle_accessoriesLimit",
					"motorcycle_forestRuralFiresLimit",
					"motorcycle_vehicleSparePartsLimit",
					"motorcycle_trailersLimit",
					"motorcycle_vehicleChangeLimit",
					"motorcycle_cleaningValetCostsLimit",
					"motorcycle_keysAndLocksLimit",
					"motorcycle_emergencyCostsLimit",
					"motorcycle_newCarOptionLimit",
					"motorcycle_personalInjuryLimit",
					"motorcycle_salvageLimit",
					"motorcycle_glassExtensionLimit"
				);
				break;
			case "MotorTPOPolicy":
			case "MotorTPOQuote":
			case "MotorTPFTPolicy":
			case "MotorTPFTQuote":
				termTags = List.of(
					"motorcycle_partsAvailabilityLimit",
					"motorcycle_accessoriesLimit",
					"motorcycle_forestRuralFiresLimit",
					"motorcycle_salvageLimit"
				);
				break;
			case "MotorDedicatedCompetitionCoverPolicy":
			case "MotorDedicatedCompetitionCoverQuote":
			case "MotorcycleOffRoadPolicy":
			case "MotorcycleOffRoadQuote":
				termTags = List.of(
					"motorcycle_partsAvailabilityLimit",
					"motorcycle_accessoriesLimit",
					"motorcycle_forestRuralFiresLimit",
					"motorcycle_vehicleSparePartsLimit",
					"motorcycle_trailersLimit",
					"motorcycle_salvageLimit"
				);
				break;
		}
		return termTags;
	}

	private static List<String> getAdditionalTermTags(String exposureType, String additionalTermCategory) {
		// Keep for debugging: logger.info("MAIN COVERAGE TYPE --> " + mainCoverageType);
		List<String> termTags = new ArrayList<>();
		// DEV NOTE: Keep this for future cases where additional terms may be altered depending on the exposure
		switch (exposureType) {
			case "ClassicVehicleExposureQuote":
			case "ClassicVehicleExposurePolicy":
			case "MarineTransitVehicleExposureQuote":
			case "MarineTransitVehicleExposurePolicy":
			case "MotorcycleVehicleExposureQuote":
			case "MotorcycleVehicleExposurePolicy":
			case "PartsAccessoriesLocationExposureQuote":
			case "PartsAccessoriesLocationExposurePolicy":
			case "PrestigeVehicleExposureQuote":
			case "PrestigeVehicleExposurePolicy":
			case "RoadsideAssistanceExposureQuote":
			case "RoadsideAssistanceExposurePolicy":
			case "TrailerExposureQuote":
			case "TrailerExposurePolicy":
				termTags = getAdditionaTermTagsByCategory(additionalTermCategory);
				break;
			default:
				break;
		}
		return termTags;
	}

	private static List<String> getAdditionaTermTagsByCategory(String additionalTermCategory) {
		List<String> termTags = new ArrayList<>();
		switch (additionalTermCategory) {
			case "windscreen":
				termTags = List.of(
					"risk_windscreen500Limit",
					"risk_windscreen750Limit",
					"risk_windscreen1000Limit",
					"risk_windscreen1250Limit",
					"risk_windscreen1500Limit",
					"risk_windscreen1750Limit",
					"risk_windscreen2000Limit",
					"risk_windscreen2000Limit"
				);
				break;
			case "notGaraged":
				termTags = List.of(
					"risk_notGaraged1Limit",
					"risk_notGaraged2Limit",
					"risk_notGaraged3Limit"
				);
				break;
			case "misc":
			default:
				termTags = List.of(
					"risk_clause20Limit",
					"risk_clause20ValuationLimit",
					"risk_clause20PhotosLimit",
					"risk_namedDriversOnly"
				);
				break;
		}
		return termTags;
	}

	private static CustomCoverageTerm getCoverageTermObject(String termTag, String termType, boolean termDefault) {
		Optional<CustomCoverageTermEnum> termObject = CustomCoverageTermEnum.fromTag(termTag);
		if (termObject.isPresent()) {
			return new CustomCoverageTerm(
				termDefault,
				termObject.get().getLabel(),
				"",
				termTag,
				termObject.get().getTitle(),
				termType
			);
		} else {
			return new CustomCoverageTerm(
				termDefault,
				termTag + " INVALID",
				"",
				termTag,
				"INVALID",
				termType
			);
		}
	}

}
