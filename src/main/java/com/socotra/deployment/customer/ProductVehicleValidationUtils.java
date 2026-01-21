package com.socotra.deployment.customer;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.socotra.coremodel.Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.*;

public class ProductVehicleValidationUtils {

	private ProductVehicleValidationUtils() {}
	private static final Logger logger = LoggerFactory.getLogger(ValidationPluginImpl.class);
	private static final ObjectMapper mapper = new ObjectMapper();


	// ========== EXPOSURE FUNCTIONS ==========
	/*
	 * validateExposureVehicleCoverages
	 * Checks if:
	 * - If there's at least one vehicle exposure
	 * - If there's only ONE main coverage under each vehicle exposure (there can only be one main coverage per exposure)
	 * - The main coverage matches the current graph / product hierarchy setup
	 * - Vehicle Classification and Type matches selected coverage
	 * Returns:
	 * - List<String> of errors compiled in relation to the coverage hierarchy and setup.
	 */
	public static List<String> validateExposureVehicleCoverages(Collection<Element> quoteElements) {
		List<String> errors = new ArrayList<>();
		List<Element> vehicleExposures = DataExtractionUtils.extractVehicleExposureElements(quoteElements);

		// Loop through each exposure group
		vehicleExposures.stream().forEach(exposure -> {

			List<Element> mainCoverageElements = new ArrayList(exposure.elements());
			// logger.info("Main Coverage Elements -----> " + mainCoverageElements.toString());

			// Step 1 - Check main coverage count (should ONLY be 1)
			if (mainCoverageElements.size() != 1) {
				errors.add("INVALID: You must only have ONE (1) main coverage (ie., 'RestorationLaidUpQuote', 'ClassicFullCoverQuote', etc.) selected under " + exposure.type() + " : " + exposure.locator() + ". You currently have " + mainCoverageElements.size() + ".");
				// Step 2 - Validate Main Coverage Count + Hierarchy
			} else {
				// Step 2.a. - Check Main Coverage Hierarchy
				Element mainCoverage = mainCoverageElements.get(0); // Since this is inside an else statement, we always assume that there's one 1 main coverage AND is not empty
				logger.info("MAIN COVERAGE --- " + mainCoverage.type());
				errors.addAll(validateCoverageHierarchy(mainCoverage, exposure.type()));

				// Step 2.b. - Validate Vehicle - Coverage Compatibility
				Map<String, Object> vehicleDetails = (Map<String, Object>) exposure.data().get("vehicleDetails");
				errors.addAll(validateVehicleCoverageCompatibility(vehicleDetails, mainCoverage, exposure.type()));
			}

		});
		return errors;
	}

	/*
	 * validateCoverageHierarchy
	 * Checks if:
	 * - The main coverage matches the current graph / product hierarchy setup
	 * Returns:
	 * - List<String> of errors compiled in relation to the coverage hierarchy and setup.
	 */
	private static List<String> validateCoverageHierarchy(Element mainCoverageElement, String exposureType) {
		List<String> errors = new ArrayList<>();
		List<String> validMainCoverages = new ArrayList<>();
		String mainCoverageType = mainCoverageElement.type();

		// Step 1 - List all Valid Main Coverages in accordance to
		switch (exposureType) {
			case "ClassicVehicleExposureQuote":
			case "ClassicVehicleExposurePolicy":
				validMainCoverages = List.of(
						"RestorationLaidUpQuote",
						"RestorationLaidUpPolicy",
						"ClassicFullCoverQuote",
						"ClassicFullCoverPolicy",
						"TPFTQuote",
						"TPFTPolicy",
						"KartCoverQuote",
						"KartCoverPolicy",
						"CCTPOQuote",
						"CCTPOPolicy",
						"CCRoadRaceRallyQuote",
						"CCRoadRaceRallyPolicy",
						"CCDedicatedCompetitionCoverQuote",
						"CCDedicatedCompetitionCoverPolicy"
				);
				break;
			case "PrestigeVehicleExposureQuote":
			case "PrestigeVehicleExposurePolicy":
				validMainCoverages = List.of(
						"RestorationLaidUpQuote",
						"RestorationLaidUpPolicy",
						"PrestigeFullCoverQuote",
						"PrestigeFullCoverPolicy",
						"RoadRaceRallyQuote",
						"RoadRaceRallyPolicy",
						"DedicatedCompetitionCoverQuote",
						"DedicatedCompetitionCoverPolicy",
						"PCTPOQuote",
						"PCTPOPolicy"
				);
				break;
			case "MotorcycleVehicleExposureQuote":
			case "MotorcycleVehicleExposurePolicy":
				validMainCoverages = List.of(
						"RestorationLaidUpQuote",
						"RestorationLaidUpPolicy",
						"MotorFullCoverQuote",
						"MotorFullCoverPolicy",
						"MotorTPFTQuote",
						"MotorTPFTPolicy",
						"MotorcycleOffRoadQuote",
						"MotorcycleOffRoadPolicy",
						"MotorTPOQuote",
						"MotorTPOPolicy",
						"MotorDedicatedCompetitionCoverQuote",
						"MotorDedicatedCompetitionCoverPolicy"
				);
				break;
			case "MarineTransitVehicleExposureQuote":
			case "MarineTransitVehicleExposurePolicy":
				validMainCoverages = List.of("TransitQuote", "TransitPolicy");
				break;
			default:
				errors.add("(S) MAIN COVERAGE is NOT a valid selectable main coverage for " + exposureType);
				break;
		}

		// Step 2 - Check if Main Coverage selected is valid under the heirarchy or not
		if (validMainCoverages.contains(mainCoverageType)) {
			// Step 3 - Loop through each extension and check their hierarchy
			logger.info("EXTENSIONS FOUND FOR: " + mainCoverageType);
			List<Element> coverageExtensions = new ArrayList<>(mainCoverageElement.elements());
			for (int i = 0; i < coverageExtensions.size(); i++) {
				Element coverageExtension = coverageExtensions.get(i);
				logger.info("EXTENSION " + i + " : " + coverageExtension.type());
				logger.info("TEST EXTENSION " + i + " : " + coverageExtension.type());
				// Step 4 - Check if Main Coverage is Full Cover and Validate Track Day and Targa Tour Driver Ages

				mapper.registerModule(new JavaTimeModule()); // for LocalDate, Instant, etc.
				mapper.registerModule(new Jdk8Module());
				mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

				switch (coverageExtension.type()) {
					case "OptionalTrackDayQuote": {
						OptionalTrackDayQuote optionalTrackDay = mapper.convertValue(coverageExtension, OptionalTrackDayQuote.class);

						// Get the driver's date of birth
						LocalDate driverDOB = optionalTrackDay.data().trackDayDetails().eventDriverDetails().driverDOB();

						if (driverDOB != null && !isOver18(driverDOB)) {
							errors.add("Track Day driver should be over 18.");
						}
						break;
					}

					case "OptionalTargaTourQuote": {
						OptionalTargaTourQuote targaTour = mapper.convertValue(coverageExtension, OptionalTargaTourQuote.class);
						logger.info("targa tour: " + targaTour.toString());
						TargaTourDetails targaTourDetails = targaTour.data().targaTourDetails();
						LocalDate targaTourDriverDOB = targaTourDetails.eventDriverDetails().driverDOB();

						if (targaTourDriverDOB != null && !isOver18(targaTourDriverDOB)) {
							errors.add("Targa Tour driver should be over 18.");
						}
						LocalDate targaTourCoDriverDOB = targaTourDetails.coDriverDetails().driverDOB();
						;

						if (targaTourDetails.driverTargaCoDriver() &&
								targaTourCoDriverDOB != null &&
								!isOver18(targaTourCoDriverDOB)) {
							errors.add("Targa Tour co-driver should be over 18.");
						}
						break;
					}

					default:
						break;
				}
			}
		} else {
			errors.add("MAIN COVERAGE is NOT a valid selectable main coverage for " + exposureType);
		}

		return errors;
	}

	/*
	 * validateVehicleCoverageCompatibility
	 * Checks if:
	 * - All vehicles in the exposure are compatible with the main coverage selection.
	 * Returns:
	 * - List<String> of errors compiled in relation to the coverage hierarchy and setup.
	 */
	private static List<String> validateVehicleCoverageCompatibility(Map<String, Object> vehicleDetails, Element mainCoverage, String exposureType) {
		logger.info("CHECK VEHICLES FOR " + exposureType + " -> " + mainCoverage.type());
		List<String> errors = new ArrayList<>();
		List<String> validClassifications = getValidClassifications(exposureType);
		logger.info("exposureType = " + exposureType + " getValidClassifications = " + validClassifications);
		errors.addAll(validateVehicleDetails(vehicleDetails, validClassifications, mainCoverage, exposureType));
		return errors;
	}

	private static List<String> validateVehicleDetails(Map<String, Object> vehicle, List<String> validClassifications, Element mainCoverage, String exposureType) {
		List<String> errors = new ArrayList<>();
		String classification = (String) vehicle.get("vehicleClassification");
		String description = (String) vehicle.get("vehicleDescription");
		String racingSubClass = (String) vehicle.get("vehicleRacingSubClassification");
		String vin = (String) vehicle.get("vehicleVIN");

		logger.info("VIN : " + vin + " | CLASS: " + classification + " | DESC: " + description + " | RACING SUB: " + racingSubClass);

		// Step 1 - Validate if Exposure Type matches vehicle classification
		// No need to check for MarineTransitVehicleExposureQuote
		if (exposureType != "MarineTransitExposureGroup" && !validClassifications.contains(classification)) {
			errors.add("INVALID: Vehicle with VIN: " + vin + " (" + classification + " is not valid for exposure group type: " + exposureType + ")");
		}

		// Step 2 - Validate Coverage based on Vehicle Classification - Race Type (Racing Sub Classification)
		// No need to check for MarineTransitVehicleExposureQuote & MotorcycleVehicleExposureQuote
		List<String> validCoverages = getValidCoveragesList(exposureType, classification, description, racingSubClass);
		if (!validCoverages.isEmpty() && !validCoverages.contains(mainCoverage.type())) {
			errors.add("INVALID: Vehicle with VIN: " + vin + " (" + mainCoverage.type() + " is not valid for vehicle classified as " + classification + " : " + racingSubClass + " | VALID COVERAGES: " + validCoverages.toString() + ")");
		}

		// Validate vehicleRacingSubClassification if vehicleDescription is not Racing
		if (!"Racing, Rally or Offroad Vehicle".equals(description)) {
			if (racingSubClass != null && !racingSubClass.isEmpty()) {
				errors.add("INVALID: vehicleRacingSubClassification: " + racingSubClass + " is not valid for vehicle description: " + description);
			}
		}

		return errors;
	}

	/*
	 * getValidClassifications
	 * Returns:
	 * - List<String> valid classifications based on the exposure type
	 */
	private static List<String> getValidClassifications(String exposureType) {
		switch (exposureType) {
			case "ClassicVehicleExposureQuote":
			case "ClassicVehicleExposurePolicy":
				// Classic Cover Classifications
				// "KART", "CLS_TRK", "MD_TRK", "HRC", "MOD", "MOD_MDN", "VVC", "C1", "C2", "C3", "C4", "MCC", "EXO", "PRS", "ACO"
				return List.of("KART", "CLS_TRK", "MD_TRK", "HRC", "MOD", "MOD_MDN", "VVC", "C1", "C2", "C3", "C4", "MCC", "EXO", "PRS", "ACO");
			case "PrestigeVehicleExposureQuote":
			case "PrestigeVehicleExposurePolicy":
				// Prestige Cover Classifications
				// "MCC", "EXO", "PRS", "ACO"
				return List.of("MCC", "EXO", "PRS", "ACO");
			case "MotorcycleVehicleExposureQuote":
			case "MotorcycleVehicleExposurePolicy":
				// Possible Motorcycle Classifications
				// "MCM"
				// Oddities: "MCCM" (Pre 2000 Motorcycle) - Different from "MCC" (Modern Classic)
				return List.of("MCCM", "MCM");
			case "MarineTransitVehicleExposureQuote":
			case "MarineTransitVehicleExposurePolicy":
				return List.of("KART", "CLS_TRK", "MD_TRK", "HRC", "MOD", "MOD_MDN", "VVC", "C1", "C2", "C3", "C4", "MCC", "MCM", "EXO", "PRS", "ACO");
			default:
				return List.of("");
		}
	}

	private static List<String> getValidCoveragesList(String exposureType, String classification, String description, String racingSubClass) {
		switch (exposureType) {
			case "MotorcycleVehicleExposureQuote":
			case "MotorcycleVehicleExposurePolicy":
				return getValidMotorcycleMainCoverages(description, racingSubClass);
			case "ClassicVehicleExposureQuote":
			case "ClassicVehicleExposurePolicy":
				return getValidClassicMainCoverages(classification, description, racingSubClass);
			case "PrestigeVehicleExposureQuote":
			case "PrestigeVehicleExposurePolicy":
				return List.of(
						"PrestigeFullCoverQuote",
						"PrestigeFullCoverPolicy",
						"PCTPOQuote",
						"PCTPOPolicy",
						"RestorationLaidUpQuote",
						"RestorationLaidUpPolicy",
						"RoadRaceRallyQuote",
						"RoadRaceRallyPolicy",
						"DedicatedCompetitionCoverQuote",
						"DedicatedCompetitionCoverPolicy"
				);
			case "MarineTransitVehicleExposureQuote":
			case "MarineTransitVehicleExposurePolicy":
				return List.of("TransitQuote", "TransitPolicy");
			default:
				return List.of("");
		}
	}

	private static List<String> getValidMotorcycleMainCoverages(String description, String racingSubClass) {
		// "Production Vehicle", "Replica or Kit Car / Motorcycle", "Pre 1950 style hotrod", "Racing, Rally or Offroad Vehicle"
		switch (description) {
			case "Racing, Rally or Offroad Vehicle":
				// "Off Road", "Rally / Targa", "On Track"
				switch (racingSubClass) {
					case "Off Road":
						return List.of("MotorcycleOffRoadQuote", "MotorcycleOffRoadPolicy");
					case "Rally / Targa":
					case "On Track":
					default:
						return List.of("MotorDedicatedCompetitionCoverQuote", "MotorDedicatedCompetitionCoverPolicy");
				}
			case "Production Vehicle":
			case "Replica or Kit Car / Motorcycle":
			case "Pre 1950 style hotrod":
				return List.of(
						"MotorFullCoverQuote",
						"MotorFullCoverPolicy",
						"MotorTPFTQuote",
						"MotorTPFTPolicy",
						"MotorTPOQuote",
						"MotorTPOPolicy",
						"RestorationLaidUpQuote",
						"RestorationLaidUpPolicy"
				);
			default:
				return List.of("");
		}
	}

	private static List<String> getValidClassicMainCoverages(String classification, String description, String racingSubClass) {
		// If classification is KART, the only valid mainCoverage is KartCoverQuote.
		boolean isKart = Objects.equals(classification, "KART");
		if (isKart) {
			return List.of("KartCoverQuote");
		} else {
			// "Production Vehicle", "Replica or Kit Car / Motorcycle", "Pre 1950 style hotrod", "Racing, Rally or Offroad Vehicle"
			switch (description) {
				case "Racing, Rally or Offroad Vehicle":
					// "Off Road", "Rally / Targa", "On Track"
					switch (racingSubClass) {
						case "Off Road":
							return List.of(
									"ClassicFullCoverQuote",
									"ClassicFullCoverPolicy",
									"TPFTQuote",
									"TPFTPolicy",
									"CCTPOQuote",
									"CCTPOPolicy",
									"RestorationLaidUpQuote",
									"RestorationLaidUpPolicy"
							);
						case "Rally / Targa":
							return List.of("CCRoadRaceRallyQuote", "CCRoadRaceRallyPolicy");
						case "On Track":
						default:
							return List.of("CCDedicatedCompetitionCoverQuote", "CCDedicatedCompetitionCoverPolicy");
					}
				case "Production Vehicle":
				case "Replica or Kit Car / Motorcycle":
				case "Pre 1950 style hotrod":
					return List.of(
							"ClassicFullCoverQuote",
							"ClassicFullCoverPolicy",
							"TPFTQuote",
							"TPFTPolicy",
							"CCTPOQuote",
							"CCTPOPolicy",
							"RestorationLaidUpQuote",
							"RestorationLaidUpPolicy"
					);
				default:
					return List.of("");
			}
		}
	}

	private static boolean isOver18(LocalDate birthdate) {
		LocalDate today = LocalDate.now();
		return birthdate.plusYears(18).isBefore(today);
	}
}
