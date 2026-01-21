package com.socotra.deployment.customer;
import com.socotra.coremodel.*;
import com.socotra.deployment.*;
import com.socotra.platform.tools.ULID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import java.lang.reflect.Method;

public class DataExtractionUtils {
	private static final TableLookUpUtils tableLookUpUtils =
			new TableLookUpUtils(ResourceSelectorFactory.getInstance());

	private static final Logger logger = LoggerFactory.getLogger(DataExtractionUtils.class);

	private static final List<String> validMainCoverages = List.of(
			"ClassicMainCoveragesQuote",
			"PrestigeMainCoveragesQuote",
			"MotorcycleMainCoveragesQuote",
			"MarineTransitMainCoveragesQuote"
	);

	/*
	 * displayClassDeclaredMethods (for development and testing only)
	 * Returns:
	 * - returns list class methods
	 */
	public static void logClassMethods(Class<?> clazz) {
		logger.info("=== Inspecting class: " + clazz.getName() + " ===");
		Method[] publicMethods = clazz.getMethods();
		for (Method m : publicMethods) {
			logger.info("PUBLIC METHOD ---> " + m.getName()
					+ " | Return: " + m.getReturnType().getSimpleName());
		}

		Method[] declaredMethods = clazz.getDeclaredMethods();
		for (Method m : declaredMethods) {
			logger.info("DECLARED METHOD ---> " + m.getName()
					+ " | Return: " + m.getReturnType().getSimpleName());
		}
	}

	/*
	 * fetchAccount
	 * Returns:
	 * - PersonAccountRequest returns person account data based on locator
	 */
	public static Object fetchAccount(ULID locator) {
		try {
			return DataFetcherFactory.get().getAccount(locator);
		} catch (ClassCastException e) {
			return null;
		}
	}

	// ========== QUOTE - Trailer Exposure ==========
	public static List<TrailerExposureQuote> fetchUpdatedTrailerExposureQuote(List<TrailerExposureQuote> trailerExposures) {
		ShortCodeVariables SHORTCODE = tableLookUpUtils.getInsurerShortName();
		return trailerExposures.stream()
				.map(exposure -> {
					var dataBuilder = exposure.data().toBuilder()
							.insurerShortName(SHORTCODE.TRAILER());
					if (exposure.data().underwritingDetails() == null) {
						dataBuilder.underwritingDetails(DataExtractionUtils.generateNewUnderwritingDetails());
					}
					if (exposure.data().aggregatedAdditionalTerms() == null) {
						dataBuilder.aggregatedAdditionalTerms(
								CoverageTermUtils.generateAdditionalCoverageTerms(exposure.type())
						);
					}
					return exposure.toBuilder()
							.data(dataBuilder.build())
							.build();
				})
				.toList();
	}

	// ========== Broker Details - Update Precommit ==========
	public static PolicyBrokerDetails fetchUpdatedBrokerDetails(Object accountObj, PolicyBrokerDetails quoteBroker, ULID accountLocator) {
		String branchCode = null;
		String branchName = null;
		String brokerType = null;
		String distChannel = null;
		
		if (accountObj instanceof PersonAccount account) {
			distChannel = account.data().distributionChannel().channel();
			if (account.data().broker() != null && "Broker".equals(distChannel)) {
				branchCode = account.data().broker().branchCode();
				branchName = account.data().broker().branchName();
				brokerType = account.data().broker().brokerType();
			}
			if ("Direct".equals(distChannel)) {
				branchName = "N/A - Direct Account";
			}
		} else if (accountObj instanceof OrganisationAccount account) {
			distChannel = account.data().distributionChannel().channel();
			if (account.data().broker() != null && "Broker".equals(distChannel)) {
				branchCode = account.data().broker().branchCode();
				branchName = account.data().broker().branchName();
				brokerType = account.data().broker().brokerType();
			}
			if ("Direct".equals(distChannel)) {
				branchName = "N/A - Direct Account";
			}
		} else {
			logger.warn("Unknown account type for locator {}", accountLocator);
		}

		PolicyBrokerDetails brokerDetails = null;
		if (quoteBroker != null && "Broker".equals(distChannel)) {
			brokerDetails = quoteBroker.toBuilder()
				.branchCode(branchCode)
				.branchName(branchName)
				.brokerType(brokerType)
				.build();
		} else if (quoteBroker == null && "Direct".equals(distChannel)) {
			var brokerDetailsBuilder = new PolicyBrokerDetails.PolicyBrokerDetailsBuilder();
			brokerDetails = brokerDetailsBuilder
				.branchName("N/A - Direct Account")
				.creditTerms(0)
				.brokerageRate(BigDecimal.valueOf(0.0))
			.build();
		} else {
			var brokerDetailsBuilder = new PolicyBrokerDetails.PolicyBrokerDetailsBuilder();
			brokerDetails = brokerDetailsBuilder
				.branchName("N/A - Distribution Channel Invalid / Not Found")
				.creditTerms(0)
				.brokerageRate(BigDecimal.valueOf(0.0))
			.build();
			logger.warn("Broker Details ambiguous with distribution channel value: " + distChannel);
		}
		return brokerDetails;
	}

	// ========== POLICY / SEGMENT - Trailer Exposure ==========
	public static List<TrailerExposurePolicy> fetchUpdatedTrailerExposurePolicy(List<TrailerExposurePolicy> trailerExposures) {
		ShortCodeVariables SHORTCODE = tableLookUpUtils.getInsurerShortName();
		return trailerExposures.stream()
				.map(exposure -> {
					var dataBuilder = exposure.data().toBuilder()
							.insurerShortName(SHORTCODE.TRAILER());
					if (exposure.data().underwritingDetails() == null) {
						dataBuilder.underwritingDetails(DataExtractionUtils.generateNewUnderwritingDetails());
					}
					if (exposure.data().aggregatedAdditionalTerms() == null) {
						dataBuilder.aggregatedAdditionalTerms(
								CoverageTermUtils.generateAdditionalCoverageTerms(exposure.type())
						);
					}
					return exposure.toBuilder()
							.data(dataBuilder.build())
							.build();
				})
				.toList();
	}

	/*
	 * fetchUpdatedRoadsideAssistanceExposureQuote
	 * Returns:
	 * - RoadsideAssistanceExposureQuote returns updated RoadsideAssistanceExposureQuote
	 */
	public static RoadsideAssistanceExposureQuote fetchUpdatedRoadsideAssistanceExposureQuote(
			RoadsideAssistanceExposureQuote roadsideAssistanceExposure
	){
		if (roadsideAssistanceExposure == null || roadsideAssistanceExposure.data() == null) {
			return null;
		}
		ShortCodeVariables SHORTCODE = tableLookUpUtils.getInsurerShortName();
		var dataBuilder = roadsideAssistanceExposure.data().toBuilder()
				.insurerShortName(SHORTCODE.ROADSIDE_ASSISTANCE());
		if (roadsideAssistanceExposure.data().aggregatedAdditionalTerms() == null) {
			dataBuilder.aggregatedAdditionalTerms(
					CoverageTermUtils.generateAdditionalCoverageTerms(roadsideAssistanceExposure.type())
			);
		}
		return roadsideAssistanceExposure.toBuilder()
				.data(dataBuilder.build())
				.build();
	}

	/*
	 * fetchUpdatedRoadsideAssistanceExposurePolicy
	 * Returns:
	 * - RoadsideAssistanceExposurePolicy returns updated RoadsideAssistanceExposurePolicy
	 */
	public static RoadsideAssistanceExposurePolicy fetchUpdatedRoadsideAssistanceExposurePolicy(
			RoadsideAssistanceExposurePolicy roadsideAssistanceExposure
	){
		if (roadsideAssistanceExposure == null || roadsideAssistanceExposure.data() == null) {
			return null;
		}
		ShortCodeVariables SHORTCODE = tableLookUpUtils.getInsurerShortName();
		var dataBuilder = roadsideAssistanceExposure.data().toBuilder()
				.insurerShortName(SHORTCODE.ROADSIDE_ASSISTANCE());
		if (roadsideAssistanceExposure.data().aggregatedAdditionalTerms() == null) {
			dataBuilder.aggregatedAdditionalTerms(
					CoverageTermUtils.generateAdditionalCoverageTerms(roadsideAssistanceExposure.type())
			);
		}
		return roadsideAssistanceExposure.toBuilder()
				.data(dataBuilder.build())
				.build();
	}

	/*
	 * QUOTE level for location exposure automation
	 * Returns:
	 * - PartsAccessoriesLocationExposureQuote returns updated PartsAccessoriesLocationExposureQuote
	 */
	public static List<PartsAccessoriesLocationExposureQuote> fetchUpdatedCalculatedLocationExposureQuote(
			List<PartsAccessoriesLocationExposureQuote> locationExposures)
	{
		ShortCodeVariables SHORTCODE = tableLookUpUtils.getInsurerShortName();
		return locationExposures.stream()
				.map(exposure -> {
					BigDecimal locationTotal = BigDecimal.ZERO;
					boolean isSparePartsEnabled = exposure.data().sparePartsUIFlag();
					boolean isAccessoriesEnabled = exposure.data().accessoriesUIFlag();
					if (isSparePartsEnabled) {
						PartsOptionalExtensionDetails partsDetails = exposure.data().partsOptionalExtensionDetails();
						if (partsDetails.partsSumInsured() instanceof BigDecimal) {
							locationTotal = locationTotal.add((BigDecimal) partsDetails.partsSumInsured());
							// logger.info("SPARE PARTS VALUE BD " + partsDetails.partsSumInsured());
						} else {
							locationTotal = locationTotal.add(new BigDecimal(partsDetails.partsSumInsured().toString()));
							// logger.info("SPARE PARTS VALUE ST " + partsDetails.partsSumInsured());
						}
					}
					if (isAccessoriesEnabled) {
						AccessoriesOptionalExtensionDetails accessoriesDetails = exposure.data().accessoriesOptionalExtensionDetails();
						if (accessoriesDetails.accessoriesSumInsured() instanceof BigDecimal) {
							locationTotal = locationTotal.add((BigDecimal) accessoriesDetails.accessoriesSumInsured());
							// logger.info("ACC VALUE BD " + accessoriesDetails.accessoriesSumInsured());
						} else {
							locationTotal = locationTotal.add(new BigDecimal(accessoriesDetails.accessoriesSumInsured().toString()));
							// logger.info("ACC VALUE ST " + accessoriesDetails.accessoriesSumInsured());
						}
					}
					var dataBuilder = exposure.data().toBuilder()
							.insurerShortName(SHORTCODE.PARTS_ACCESSORIES_LOCATION())
							.totalSumInsured(locationTotal);
					if (exposure.data().underwritingDetails() == null) {
						dataBuilder.underwritingDetails(DataExtractionUtils.generateNewUnderwritingDetails());
					}
					if (exposure.data().aggregatedAdditionalTerms() == null) {
						dataBuilder.aggregatedAdditionalTerms(
								CoverageTermUtils.generateAdditionalCoverageTerms(exposure.type())
						);
					}
					return exposure.toBuilder()
							.data(dataBuilder.build())
							.build();
				})
				.toList();
	}

	/*
	 * POLICY / SEGMENT level for location exposure automation
	 * Returns:
	 * - PartsAccessoriesLocationExposureQuote returns updated PartsAccessoriesLocationExposureQuote
	 */
	public static List<PartsAccessoriesLocationExposurePolicy> fetchUpdatedCalculatedLocationExposurePolicy(
			List<PartsAccessoriesLocationExposurePolicy> locationExposures)
	{
		ShortCodeVariables SHORTCODE = tableLookUpUtils.getInsurerShortName();
		return locationExposures.stream()
				.map(exposure -> {
					BigDecimal locationTotal = BigDecimal.ZERO;
					boolean isSparePartsEnabled = (exposure.data().sparePartsUIFlag() != null) ? exposure.data().sparePartsUIFlag() : false;
					boolean isAccessoriesEnabled = (exposure.data().accessoriesUIFlag() != null) ? exposure.data().accessoriesUIFlag() : false;

					if (isSparePartsEnabled) {
						PartsOptionalExtensionDetails partsDetails = exposure.data().partsOptionalExtensionDetails();
						if (partsDetails.partsSumInsured() instanceof BigDecimal) {
							locationTotal = locationTotal.add((BigDecimal) partsDetails.partsSumInsured());
							// logger.info("SPARE PARTS VALUE BD " + partsDetails.partsSumInsured());
						} else {
							locationTotal = locationTotal.add(new BigDecimal(partsDetails.partsSumInsured().toString()));
							// logger.info("SPARE PARTS VALUE ST " + partsDetails.partsSumInsured());
						}
					}
					if (isAccessoriesEnabled) {
						AccessoriesOptionalExtensionDetails accessoriesDetails = exposure.data().accessoriesOptionalExtensionDetails();
						if (accessoriesDetails.accessoriesSumInsured() instanceof BigDecimal) {
							locationTotal = locationTotal.add((BigDecimal) accessoriesDetails.accessoriesSumInsured());
							// logger.info("ACC VALUE BD " + accessoriesDetails.accessoriesSumInsured());
						} else {
							locationTotal = locationTotal.add(new BigDecimal(accessoriesDetails.accessoriesSumInsured().toString()));
							// logger.info("ACC VALUE ST " + accessoriesDetails.accessoriesSumInsured());
						}
					}
					var dataBuilder = exposure.data().toBuilder()
							.insurerShortName(SHORTCODE.PARTS_ACCESSORIES_LOCATION())
							.totalSumInsured(locationTotal);
					if (exposure.data().underwritingDetails() == null) {
						dataBuilder.underwritingDetails(DataExtractionUtils.generateNewUnderwritingDetails());
					}
					if (exposure.data().aggregatedAdditionalTerms() == null) {
						dataBuilder.aggregatedAdditionalTerms(
								CoverageTermUtils.generateAdditionalCoverageTerms(exposure.type())
						);
					}
					return exposure.toBuilder()
							.data(dataBuilder.build())
							.build();
				})
				.toList();
	}

	/*
	 * calculateQuoteTotalSumInsured
	 * Returns:
	 * - BigDecimal returns calculated quote total sum insured
	 */
	public static BigDecimal calculateQuoteTotalSumInsured(Collection<Element> quoteElements) {
		BigDecimal totalSumInsured = BigDecimal.ZERO;
		BigDecimal vehicleExposuresSumInsured = fetchAllVehicleExposuresSumInsuredTotal(quoteElements);
		BigDecimal locationExposuresSumInsured = fetchAllLocationExposuresSumInsuredTotal(quoteElements);
		BigDecimal trailerExposuresSumInsured = fetchAllTrailerExposuresSumInsuredTotal(quoteElements);
		logger.info("VEHICLE SUM INSURED --> " + vehicleExposuresSumInsured);
		logger.info("LOCATION SUM INSURED --> " + locationExposuresSumInsured);
		logger.info("TRAILER SUM INSURED --> " + trailerExposuresSumInsured);
		totalSumInsured = totalSumInsured.add(vehicleExposuresSumInsured);
		totalSumInsured = totalSumInsured.add(locationExposuresSumInsured);
		totalSumInsured = totalSumInsured.add(trailerExposuresSumInsured);
		return totalSumInsured;
	}

	/*
	 * fetchAllVehicleExposuresSumInsuredTotal
	 * Returns:
	 * - returns BigDecimal SUM TOTAL of ALL vehicle exposures sumInsured
	 */
	public static BigDecimal fetchAllVehicleExposuresSumInsuredTotal(Collection<Element> quoteElements) {
		List<Element> vehicleExposures = extractVehicleExposureElements(quoteElements);
		BigDecimal total = vehicleExposures.stream()
				.map(elem -> {
					return (Map<String, Object>) elem.data().get("vehicleDetails");
				})
				.filter(Objects::nonNull)
				.map(vehicleDetail -> {
					Object sumInsured = vehicleDetail.get("sumInsured");
					if (sumInsured != null) {
						if (vehicleDetail.get("sumInsured") instanceof BigDecimal) {
							return (BigDecimal) vehicleDetail.get("sumInsured");
						} else {
							return new BigDecimal(vehicleDetail.get("sumInsured").toString());
						}
					} else {
						return BigDecimal.ZERO;
					}
				})
				.reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
		return total;
	}

	/*
	 * fetchAllLocationExposuresSumInsuredTotal
	 * Returns:
	 * - returns BigDecimal SUM TOTAL of ALL location exposures:
	 * (if accessoriesUIFlag = true) accessoriesSumInsured + (if accessoriesSumInsured = true) partsSumInsured
	 */
	private static BigDecimal fetchAllLocationExposuresSumInsuredTotal(Collection<Element> quoteElements) {
		List<Element> locationExposures = extractLocationExposureElements(quoteElements);
		BigDecimal total = locationExposures.stream()
				.map(elem -> {
					Boolean isSparePartsEnabled = (elem.data().get("sparePartsUIFlag") != null) ? (Boolean) elem.data().get("sparePartsUIFlag") : false;
					Boolean isAccessoriesEnabled = (elem.data().get("accessoriesUIFlag") != null) ? (Boolean) elem.data().get("accessoriesUIFlag") : false;

					BigDecimal locationTotal = BigDecimal.ZERO;
					// logger.info("IS SPARE PARTS ENABLED --- " + isSparePartsEnabled);
					if (isSparePartsEnabled) {
						Map<String, Object> partsDetails = (Map<String, Object>) elem.data().get("partsOptionalExtensionDetails");
						if (partsDetails.get("partsSumInsured") instanceof BigDecimal) {
							locationTotal = locationTotal.add((BigDecimal) partsDetails.get("partsSumInsured"));
							// logger.info("SPARE PARTS VALUE BD " + partsDetails.get("partsSumInsured"));
						} else {
							locationTotal = locationTotal.add(new BigDecimal(partsDetails.get("partsSumInsured").toString()));
							// logger.info("SPARE PARTS VALUE ST " + partsDetails.get("partsSumInsured"));
						}
					}
					// logger.info("IS ACC PARTS ENABLED locationTotal --- " + isAccessoriesEnabled + " --- " + locationTotal);
					if (isAccessoriesEnabled) {
						Map<String, Object> accessoriesDetails = (Map<String, Object>) elem.data().get("accessoriesOptionalExtensionDetails");
						if (accessoriesDetails.get("accessoriesSumInsured") instanceof BigDecimal) {
							locationTotal = locationTotal.add((BigDecimal) accessoriesDetails.get("accessoriesSumInsured"));
							// logger.info("ACCESSORIES VALUE BD " + accessoriesDetails.get("accessoriesSumInsured"));
						} else {
							locationTotal = locationTotal.add(new BigDecimal(accessoriesDetails.get("accessoriesSumInsured").toString()));
							// logger.info("ACCESSORIES VALUE ST " + accessoriesDetails.get("accessoriesSumInsured").toString());
						}
					}
					//logger.info("locationTotal " + locationTotal);
					return locationTotal;
				})
				.reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
		return total;
	}

	/*
	 * fetchAllTrailerExposuresSumInsuredTotal
	 * Returns:
	 * - returns BigDecimal SUM TOTAL of ALL trailer exposures trailerSumInsured
	 */
	private static BigDecimal fetchAllTrailerExposuresSumInsuredTotal(Collection<Element> quoteElements) {
		List<Element> trailerExposures = extractTrailerExposureElements(quoteElements);
		BigDecimal total = trailerExposures.stream()
				.map(elem -> {
					if (elem.data().get("trailerSumInsured") instanceof BigDecimal) {
						return (BigDecimal) elem.data().get("trailerSumInsured");
					} else {
						return new BigDecimal(elem.data().get("trailerSumInsured").toString());
					}
				})
				.reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
		return total;
	}

	/*
	 * extractMainCoverageElements
	 * Returns:
	 * - List<Element> list of main coverage group elements based on exposureGroup
	 */
	public static List<Element> extractMainCoverageElements(Element exposureGroup) {
		List<Element> exposureGroupElements = extractExposureGroupElementsAsList(exposureGroup);
		return exposureGroupElements.stream()
				.filter(elem -> validMainCoverages.contains(elem.type()))
				.collect(Collectors.toList());
	}

	/*
	 * extractVehicleExposureElements
	 * Returns:
	 * - List<Element> list of VehicleExposureQuote ELEMENTS based on exposureGroup
	 */
	public static List<Element> extractVehicleExposureElements(Collection<Element> quoteElements) {
		return new ArrayList<>(quoteElements).stream()
				.filter(elem -> (
						Objects.equals(elem.type(), "ClassicVehicleExposureQuote") ||
								Objects.equals(elem.type(), "ClassicVehicleExposurePolicy") ||
								Objects.equals(elem.type(), "PrestigeVehicleExposureQuote") ||
								Objects.equals(elem.type(), "PrestigeVehicleExposurePolicy") ||
								Objects.equals(elem.type(), "MotorcycleVehicleExposureQuote") ||
								Objects.equals(elem.type(), "MotorcycleVehicleExposurePolicy") ||
								Objects.equals(elem.type(), "MarineTransitVehicleExposureQuote") ||
								Objects.equals(elem.type(), "MarineTransitVehicleExposurePolicy")
				))
				.collect(Collectors.toList());
	}

	/*
	 * extractLocationExposureElements
	 * Returns:
	 * - List<Element> list of LocationExposureQuote ELEMENTS based on direct quoteElements
	 */
	public static List<Element> extractLocationExposureElements(Collection<Element> quoteElements) {
		return new ArrayList<>(quoteElements).stream()
				.filter(elem -> {
					return
							Objects.equals(elem.type(), "PartsAccessoriesLocationExposureQuote") ||
									Objects.equals(elem.type(), "PartsAccessoriesLocationExposurePolicy");
				})
				.collect(Collectors.toList());
	}

	/*
	 * extractTrailerExposureElements
	 * Returns:
	 * - List<Element> list of TrailerExposureQuote ELEMENTS based on direct quoteElements
	 */
	public static List<Element> extractTrailerExposureElements(Collection<Element> quoteElements) {
		return new ArrayList<>(quoteElements).stream()
				.filter(elem -> {
					return
							Objects.equals(elem.type(), "TrailerExposureQuote") ||
									Objects.equals(elem.type(), "TrailerExposurePolicy");
				})
				.collect(Collectors.toList());
	}

	/*
	 * generateNewUnderwritingDetails
	 * Returns:
	 * - Empty UnderwritingDetails object
	 */
	public static UnderwritingDetails generateNewUnderwritingDetails() {
		return new UnderwritingDetails(
				BigDecimal.valueOf(0),
				BigDecimal.valueOf(0),
				BigDecimal.valueOf(0),
				BigDecimal.valueOf(0),
				BigDecimal.valueOf(0)
		);
	}

	/*
	 * extractNamedDriversAsList
	 * Returns:
	 * - List<NamedDriverDetails> list of named drivers based on exposureGroup
	 */
	public static List<NamedDriverDetails> extractNamedDriversAsList(Collection<Element> quoteElements) {
		List<NamedDriverDetails> drivers = new ArrayList<>();
		List<Element> vehicleExposures = extractVehicleExposureElements(quoteElements);

		vehicleExposures.stream().forEach(exposure -> {
			if (exposure.data() != null) {
				Map<String, Object> vehicleDetails = (Map<String, Object>) exposure.data().get("vehicleDetails");

				if (vehicleDetails != null && vehicleDetails.get("namedDriverDetails") instanceof List) {
					List<Map<String, Object>> namedDriverDetails = (List<Map<String, Object>>) vehicleDetails.get("namedDriverDetails");

					if (namedDriverDetails != null) {
						namedDriverDetails.stream()
								.filter(Objects::nonNull)
								.forEach(driver -> {
									drivers.add(new NamedDriverDetails(
											getValue(driver, "vehicleDriverAge", Integer.class),
											getValue(driver, "vehicleDriverCountry", String.class),
											LocalDate.parse(getValue(driver, "vehicleDriverDOB", String.class)),
											getValue(driver, "vehicleDriverFirstName", String.class),
											getValue(driver, "vehicleDriverLastName", String.class),
											getValue(driver, "vehicleDriverLicenceClass", List.class),
											getValue(driver, "vehicleDriverLicenceType", List.class),
											getValue(driver, "vehicleDriverLicenceYear", Integer.class),
											getValue(driver, "vehicleDriverMainFlag", Boolean.class)
									));
								});
					}
				}
			}
		});
		return drivers;
	}


	@SuppressWarnings("unchecked")
	private static <T> T getValue(Map<String, Object> map, String key, Class<T> clazz) {
		Object value = map.get(key);
		if (value == null) return null;
		if (clazz.isInstance(value)) return clazz.cast(value);
		if (clazz == Integer.class && value instanceof Number) return clazz.cast(((Number) value).intValue());
		if (clazz == String.class) return clazz.cast(value.toString());
		return null;
	}

	/*
	 * [PRIVATE] extractExposureGroupElementsAsList
	 * Returns:
	 * - List<Element> extract all elements of an exposure group and cast it as a List
	 */
	private static List<Element> extractExposureGroupElementsAsList(Element exposureGroup) {
		return new ArrayList<>(exposureGroup.elements());
	}

	public static Instant setTo4PM(Instant inputInstant) {
		// Convert Instant to OffsetDateTime
		OffsetDateTime dateTime = OffsetDateTime.ofInstant(inputInstant, ZoneId.of("Pacific/Auckland"));

		// Set time to 4 PM
		OffsetDateTime updatedDateTime = dateTime.withHour(16).withMinute(0).withSecond(0).withNano(0);

		// Convert back to Instant
		return updatedDateTime.toInstant();
	}

	public static PreCommitTransactionResponse constructPreCommitTransactionResponse(
			TransactionCategory transactionCategory,
			Collection<ChangeInstructionHolder> changeInstructions
	) {
		PreCommitTransactionResponse response;
		PreCommitTransactionResponse.PreCommitTransactionResponseBuilder builder = PreCommitTransactionResponse.builder();
		switch (transactionCategory) {
			case change, cancellation, renewal, reinstatement, aggregate -> {
				changeInstructions.forEach(instruction -> {
					// --- Params Instruction
					if (instruction.paramsInstruction().isPresent()) {
						logger.info("INSTRUCTION PARAMS PRESENT --> " + instruction.paramsInstruction());
						ParamsChangeInstruction paramsChangeInstruction = instruction.paramsInstruction().orElseThrow();
						builder.addChangeInstruction(
										ChangeInstructionHolder.builder()
												.paramsInstruction(
														paramsChangeInstruction.toBuilder()
																.effectiveTime(DataExtractionUtils.setTo4PM(paramsChangeInstruction.effectiveTime()))
																.build())
												.build()
								)
								.build();
					}
					// --- Delete Instruction
					if (instruction.deleteInstruction().isPresent()) {
						logger.info("DELETE PRESENT --> " + instruction.deleteInstruction());
						builder.addChangeInstruction(
										ChangeInstructionHolder.builder()
												.deleteInstruction(instruction.deleteInstruction())
												.build()
								)
								.build();
					}
					// --- Modify Instruction
					if (instruction.modifyInstruction().isPresent()) {
						logger.info("MODIFY PRESENT --> " + instruction.modifyInstruction());
						builder.addChangeInstruction(
										ChangeInstructionHolder.builder()
												.modifyInstruction(instruction.modifyInstruction())
												.build()
								)
								.build();
					}
					// --- Add Instruction
					if (instruction.addInstruction().isPresent()) {
						logger.info("ADD PRESENT--> " + instruction.addInstruction());
						// AddChangeInstruction updatedCI = getUpdatedVehicleChangeInstruction(instruction.addInstruction().get());
						// updateVehicleAddChangeInstruction(instruction.addInstruction().get());
						builder.addChangeInstruction(
										ChangeInstructionHolder.builder()
												.addInstruction(instruction.addInstruction())
												.build()
								)
								.build();
					}
				});
				response = builder.build();
			}
			default -> response = null;
		}
		return response;
	}

	/*
	* isAccountDirect
	* Checks if:
	* - If account's distribution channel is direct or not
	* Returns:
	* - Boolean: true if distributionChannel.channel = "Direct"; 
	*/
	public static boolean isAccountDirect(Object account) {
		boolean isPerson = account instanceof PersonAccount;
		boolean isOrg = account instanceof OrganisationAccount;
		if (isPerson) {
			PersonAccount person = (PersonAccount) account;
			return "Direct".equals(person.data().distributionChannel().channel());
		} else if (isOrg) {
			OrganisationAccount org = (OrganisationAccount) account;
			return "Direct".equals(org.data().distributionChannel().channel());
		} else {
			return false;
		}
	}

	/*
	* isStringNullOrEmpty
	* Checks if:
	* - If string is null or empty
	* Returns:
	* - Boolean: true if empty; 
	*/
	public static boolean isStringNullOrEmpty(String str) {
		return str == null || str.isEmpty();
	}

	/*
	* isPostCodeFour
	* Checks if:
	* - If string is not NULL
	* - If string "postCode" is has 4 digit decimals or not
	* Returns:
	* - Boolean: true if conditions above meet; false if otherwise 
	*/
	public static boolean isPostCodeFour(String postCode) {
		if (isStringNullOrEmpty(postCode)) {
			return false;
		} else {
			return postCode.matches("\\d{4}");
		}
	}

	/*
	 * DEPRACATED - BUT MIGHT BE USED AS REFERENCE
	 * extractVehicleDetailsAsListOfMapObject
	 * Returns:
	 * - List<Map<String, Object>> list of vehicle details mapped objects based on exposureGroup
	 */
	// public static List<Map<String, Object>> extractVehicleDetailsAsListOfMapObject(Element exposureGroup) {
	// 	List<Element> vehicleExposureElements = extractVehicleExposureElements(exposureGroup);
	// 	return vehicleExposureElements.stream()
	// 		.map(vehicleExposure -> {
	// 			return (Map<String, Object>) vehicleExposure.data().get("vehicleDetails");
	// 		})
	// 		.collect(Collectors.toList());
	// }

}
