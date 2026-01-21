package com.socotra.deployment.customer;

import com.socotra.coremodel.*;
import com.socotra.deployment.*;
import com.socotra.platform.tools.ULID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.Period;
import java.util.*;


public class RatingPluginImpl implements RatePlugin {
	private static final Logger logger = LoggerFactory.getLogger(RatingPluginImpl.class);
	private final ResourceSelectorFactory resourceSelectorFactory = ResourceSelectorFactory.getInstance();
	private final DataFetcher dataFetcher = DataFetcherFactory.get();
	private final ResourceSelector selector = resourceSelectorFactory.getSelector(Instant.now());
	private final RatingUtils quoteUtils = new RatingUtils(dataFetcher, selector);

	private final PolicyRatingUtils policyUtils = new PolicyRatingUtils(dataFetcher, resourceSelectorFactory);
	private final ResourceVariables RESOURCE_VARS = getConfigurationVariables(selector);


	@Override
	public RatingSet rate(ClassicCoverQuoteRequest request) {
		ClassicCoverQuote quote = request.quote();
		ULID quoteLocator = quote.locator();

		String policyTransactionType = EnumPolicyTransactionType.NEW_BUSINESS.getName();
		RoadsideAssistanceExposureQuote roadsideAssistance = quote.roadsideAssistanceExposure();
		Optional<ULID> roadsideAssistanceLocator = Optional.ofNullable(quote.roadsideAssistanceExposure())
				.map(RoadsideAssistanceExposure::locator);

		Optional<String> vehicleShortCode = quote.classicVehicleExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> partsAndAccessoriesShortCode = quote.partsAccessoriesLocationExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> trailerShortCode = quote.trailerExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());

		String roadsideShortCode = null;
		if (roadsideAssistance != null) {
			roadsideShortCode = roadsideAssistance.data().insurerShortName();
		}

		RatingDTO ratingDto = RatingUtils.constructClassicRatingDto(quote, roadsideAssistance, policyTransactionType, RESOURCE_VARS);

		List<RatingItem> ratingItems = handleRating(
				quote.accountLocator(),
				roadsideAssistanceLocator,
				vehicleShortCode,
				trailerShortCode,
				partsAndAccessoriesShortCode,
				roadsideShortCode,
				ratingDto,
				quote.data().broker(),
				quote.locator(),
				policyTransactionType,
				quote.startTime(),
				quote.endTime(),
				quote.data().locationExposureUIFlag(),
				quote.data().trailerExposureUIFlag()
		);
		logger.info(ratingItems.toString());
		return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
	}

	@Override
	public RatingSet rate(PrestigeCoverQuoteRequest request) {
		PrestigeCoverQuote quote = request.quote();
		ULID quoteLocator = quote.locator();
		RoadsideAssistanceExposureQuote roadsideAssistance = quote.roadsideAssistanceExposure();
		Optional<ULID> roadsideAssistanceLocator = Optional.ofNullable(quote.roadsideAssistanceExposure())
				.map(RoadsideAssistanceExposure::locator);

		Optional<String> trailerShortCode = quote.trailerExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> partsAndAccessoriesShortCode = quote.partsAccessoriesLocationExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> vehicleShortCode = quote.prestigeVehicleExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());

		String roadsideShortCode = null;
		if (roadsideAssistance  != null) {
			roadsideShortCode = quote.roadsideAssistanceExposure().data().insurerShortName();
		}

		List<RatingDTO.RiskItem> riskItemDTOs = new ArrayList<>();

		String policyTransactionType = EnumPolicyTransactionType.NEW_BUSINESS.getName();
		RatingDTO ratingDto = RatingUtils.constructPrestigeRatingDto(quote, quoteLocator, roadsideAssistance, riskItemDTOs, RESOURCE_VARS);


		List<RatingItem> ratingItems = handleRating(
				quote.accountLocator(),
				roadsideAssistanceLocator,
				vehicleShortCode,
				trailerShortCode,
				partsAndAccessoriesShortCode,
				roadsideShortCode,
				ratingDto,
				quote.data().broker(),
				quote.locator(),
				policyTransactionType,
				quote.startTime(),
				quote.endTime(),
				quote.data().locationExposureUIFlag(),
				quote.data().trailerExposureUIFlag()
		);
		return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
	}

	@Override
	public RatingSet rate(MotorcycleCoverQuoteRequest request) {
		MotorcycleCoverQuote quote = request.quote();
		ULID quoteLocator = quote.locator();
		RoadsideAssistanceExposureQuote roadsideAssistance = quote.roadsideAssistanceExposure();
		Optional<ULID> roadsideAssistanceLocator = Optional.ofNullable(quote.roadsideAssistanceExposure())
				.map(RoadsideAssistanceExposure::locator);

		Optional<String> trailerShortCode = quote.trailerExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> partsAndAccessoriesShortCode = quote.partsAccessoriesLocationExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> vehicleShortCode = quote.motorcycleVehicleExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());

		String roadsideShortCode = null;
		if (roadsideAssistance != null) {
			roadsideShortCode = quote.roadsideAssistanceExposure().data().insurerShortName();
		}
		List<RatingDTO.RiskItem> riskItemDTOs = new ArrayList<>();
		String policyTransactionType = EnumPolicyTransactionType.NEW_BUSINESS.getName();

		RatingDTO ratingDto = RatingUtils.constructMotorcycleRatingDTO(quote, quoteLocator, roadsideAssistance, riskItemDTOs, RESOURCE_VARS);

		List<RatingItem> ratingItems = handleRating(
				quote.accountLocator(),
				roadsideAssistanceLocator,
				vehicleShortCode,
				trailerShortCode,
				partsAndAccessoriesShortCode,
				roadsideShortCode,
				ratingDto,
				quote.data().broker(),
				quote.locator(),
				policyTransactionType,
				quote.startTime(),
				quote.endTime(),
				quote.data().locationExposureUIFlag(),
				quote.data().trailerExposureUIFlag()
		);
		return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
	}

	public RatingSet rate(ClassicCoverRequest request) {
		ClassicCoverSegment segment = request.segment().orElseThrow();
		Policy policy = request.policy();
		TransactionCategory transactionCategory = request.transaction().transactionCategory();
		if (transactionCategory.equals(TransactionCategory.reinstatement)) {
			Element segmentElement = segment.element();
			List<RatingItem> ratingItems = getInstallmentRatings(policy, segmentElement);

			logger.info("Installment Rating: " + ratingItems.toString());
			return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
		}

		List<Charge> pastCharges = getPastCarges(policy);

		ULID accountLocator = policy.accountLocator();
		ClassicCoverSegment.ClassicCoverSegmentData data = segment.data();
		String policyTransactionType = getTransactionType(transactionCategory);
		RoadsideAssistanceExposurePolicy roadsideAssistance = segment.roadsideAssistanceExposure();
		Optional<ULID> roadsideAssistanceLocator = Optional.ofNullable(segment.roadsideAssistanceExposure())
				.map(RoadsideAssistanceExposure::locator);

		Optional<String> trailerShortCode = segment.trailerExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> partsAndAccessoriesShortCode = segment.partsAccessoriesLocationExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> vehicleShortCode = segment.classicVehicleExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());

		String roadsideShortCode = null;
		if (roadsideAssistance != null) {
			roadsideShortCode = segment.roadsideAssistanceExposure().data().insurerShortName();
		}

		Term term = dataFetcher.getTerm(request.transaction().termLocator());
		RatingDTO ratingDto = policyUtils.constructClassicRatingDto(
				segment,
				roadsideAssistance,
				policyTransactionType,
				RESOURCE_VARS,
				accountLocator,
				pastCharges,
				term.startTime()
		);

		List<RatingItem> ratingItems = handleRating(
				accountLocator,
				roadsideAssistanceLocator,
				vehicleShortCode,
				trailerShortCode,
				partsAndAccessoriesShortCode,
				roadsideShortCode,
				ratingDto,
				data.broker(),
				segment.locator(),
				policyTransactionType,
				Optional.of(term.startTime()),
				Optional.of(segment.endTime()),
				data.locationExposureUIFlag(),
				data.trailerExposureUIFlag()
		);

		return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
	}

	public RatingSet rate(PrestigeCoverRequest request) {
		PrestigeCoverSegment segment = request.segment().orElseThrow();

		Policy policy = request.policy();
		TransactionCategory transactionCategory = request.transaction().transactionCategory();
		if (transactionCategory.equals(TransactionCategory.reinstatement)) {
			Element segmentElement = segment.element();
			List<RatingItem> ratingItems = getInstallmentRatings(policy, segmentElement);

			logger.info("Installment Rating: " + ratingItems.toString());
			return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
		}

		List<Charge> pastCharges = getPastCarges(policy);

		ULID accountLocator = policy.accountLocator();
		PrestigeCoverSegment.PrestigeCoverSegmentData data = segment.data();
		String policyTransactionType = getTransactionType(transactionCategory);
		RoadsideAssistanceExposurePolicy roadsideAssistance = segment.roadsideAssistanceExposure();
		Optional<ULID> roadsideAssistanceLocator = Optional.ofNullable(segment.roadsideAssistanceExposure())
				.map(RoadsideAssistanceExposure::locator);

		Optional<String> trailerShortCode = segment.trailerExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> partsAndAccessoriesShortCode = segment.partsAccessoriesLocationExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> vehicleShortCode = segment.prestigeVehicleExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());

		String roadsideShortCode = null;
		if (roadsideAssistance != null) {
			roadsideShortCode = segment.roadsideAssistanceExposure().data().insurerShortName();
		}

		Term term = dataFetcher.getTerm(request.transaction().termLocator());
		RatingDTO ratingDto = policyUtils.constructPrestigeRatingDto(
				segment,
				roadsideAssistance,
				policyTransactionType,
				RESOURCE_VARS,
				accountLocator,
				pastCharges,
				term.startTime()
		);

		List<RatingItem> ratingItems = handleRating(
				accountLocator,
				roadsideAssistanceLocator,
				vehicleShortCode,
				trailerShortCode,
				partsAndAccessoriesShortCode,
				roadsideShortCode,
				ratingDto,
				data.broker(),
				segment.locator(),
				policyTransactionType,
				Optional.of(term.startTime()),
				Optional.of(segment.endTime()),
				data.locationExposureUIFlag(),
				data.trailerExposureUIFlag()
		);

		return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
	}

	public RatingSet rate(MotorcycleCoverRequest request) {
		MotorcycleCoverSegment segment = request.segment().orElseThrow();

		Policy policy = request.policy();
		TransactionCategory transactionCategory = request.transaction().transactionCategory();
		if (transactionCategory.equals(TransactionCategory.reinstatement)) {
			Element segmentElement = segment.element();
			List<RatingItem> ratingItems = getInstallmentRatings(policy, segmentElement);

			logger.info("Installment Rating: " + ratingItems.toString());
			return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
		}

		List<Charge> pastCharges = getPastCarges(policy);

		ULID accountLocator = policy.accountLocator();
		MotorcycleCoverSegment.MotorcycleCoverSegmentData data = segment.data();
		String policyTransactionType = getTransactionType(transactionCategory);
		RoadsideAssistanceExposurePolicy roadsideAssistance = segment.roadsideAssistanceExposure();
		Optional<ULID> roadsideAssistanceLocator = Optional.ofNullable(segment.roadsideAssistanceExposure())
				.map(RoadsideAssistanceExposure::locator);

		Optional<String> trailerShortCode = segment.trailerExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> partsAndAccessoriesShortCode = segment.partsAccessoriesLocationExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());
		Optional<String> vehicleShortCode = segment.motorcycleVehicleExposures().stream().findFirst().map(exposure -> exposure.data().insurerShortName());

		String roadsideShortCode = null;
		if (roadsideAssistance != null) {
			roadsideShortCode = segment.roadsideAssistanceExposure().data().insurerShortName();
		}

		Term term = dataFetcher.getTerm(request.transaction().termLocator());
		RatingDTO ratingDto = policyUtils.constructMotorcycleRatingDto(
				segment,
				roadsideAssistance,
				policyTransactionType,
				RESOURCE_VARS,
				accountLocator,
				pastCharges,
				term.startTime()
		);

		List<RatingItem> ratingItems = handleRating(
				accountLocator,
				roadsideAssistanceLocator,
				vehicleShortCode,
				trailerShortCode,
				partsAndAccessoriesShortCode,
				roadsideShortCode,
				ratingDto,
				data.broker(),
				segment.locator(),
				policyTransactionType,
				Optional.of(term.startTime()),
				Optional.of(segment.endTime()),
				data.locationExposureUIFlag(),
				data.trailerExposureUIFlag()
		);

		return RatingSet.builder().ok(true).ratingItems(ratingItems).build();
	}

	private List<RatingItem> handleRating(
			ULID accountLocator,
			Optional<ULID> roadsideAssistanceExposureLocator,
			Optional<String> vehicleShortCode,
			Optional<String> trailerShortCode,
			Optional<String> partsAndAccessoriesShortCode,
			String roadsideShortCode,
			RatingDTO ratingDto,
			PolicyBrokerDetails broker,
			ULID quoteLocator,
			String policyTransactionType,
			Optional<Instant> startTime,
			Optional<Instant> endTime,
			Boolean locationExposureUIFlag,
			Boolean trailerExposuresUIFlags

	) {
		// Call rating from external rating service
		RatingResult ratingResult = getRating(RESOURCE_VARS, ratingDto);


		logger.info("rating result: " + ratingResult.toString());


		List<RatingResult.RiskItem> riskItems = ratingResult.getPolicy().getRiskItems();
		CalculationUtils.QuoteDates quoteDates = CalculationUtils.getQuoteDates(startTime, endTime);


		BigDecimal brokerageRate = broker != null ? broker.brokerageRate() : BigDecimal.ZERO;

		Optional<RatingDTO.RoadsideAssistanceExtension> roadsideAssistanceExtension = ratingDto.getPolicy().getRoadsideAssistanceExtension();

		Optional<RatingDTO.OverrideDTO> roadsideAssistanceOverrideDetails = Optional.empty();
		if (roadsideAssistanceExtension.isPresent()) {
			roadsideAssistanceOverrideDetails = roadsideAssistanceExtension.get().getOverrideDetails();
		}

		List<RatingItem> ratingItems = quoteUtils.constructRatingItems(
				quoteLocator,
				policyTransactionType,
				ratingResult,
				riskItems,
				roadsideAssistanceExposureLocator,
				roadsideAssistanceOverrideDetails,
				quoteDates.startDate(),
				quoteDates.endDate(),
				brokerageRate,
				locationExposureUIFlag,
				trailerExposuresUIFlags,
				vehicleShortCode,
				trailerShortCode,
				partsAndAccessoriesShortCode,
				roadsideShortCode
		);

//		if (!policyTransactionType.equals(EnumPolicyTransactionType.NEW_BUSINESS.getName())) return ratingItems;

		var account = dataFetcher.getAccount(accountLocator);
		QuickQuoteAccountType accountType = (account instanceof PersonAccount)
				? QuickQuoteAccountType.PERSON
				: QuickQuoteAccountType.ORGANIZATION;

		AccountBrokerDetails accountBroker;
		if (accountType == QuickQuoteAccountType.PERSON) {
			PersonAccount.PersonAccountData accountData = ((PersonAccount) account).data();
			accountBroker = accountData.broker();
		} else {
			OrganisationAccount.OrganisationAccountData accountData = ((OrganisationAccount) account).data();
			accountBroker = accountData.broker();
		}

		logger.info(ratingItems.toString());
		Period period = Period.between(quoteDates.startDate(), quoteDates.endDate());
		int durationMonths = period.getYears() * 12 + period.getMonths();
		if (accountBroker != null) {
			logger.info("Skipping Installment amounts due to existing broker");
			return ratingItems;
		}
		if (durationMonths < 3) {
			logger.info("Skipping Installment amounts due to duration");
			return ratingItems;
		}

		try {
			addInstallmentRatingItems(accountType, quoteLocator, quoteDates, ratingItems);
		} catch (Exception e) {
			logger.error("Error Retrieving Installment Amounts: " + e.toString());
			return ratingItems;
		}
		return ratingItems;
	}

	private void addInstallmentRatingItems(QuickQuoteAccountType accountType, ULID quoteLocator, CalculationUtils.QuoteDates quoteDates, List<RatingItem> ratingItems) {
		List<QuickQuoteParams> quickQuoteParams = QuickQuoteUtils.constructQuickQuote(
				quoteLocator.toString(),
				QuickQuoteUtils.getInvoicePremiumTotal(ratingItems),
				quoteDates.startDate(),
				accountType.getValue()
		);

		logger.info("Attempting to get installment amounts");
		List<QuickQuoteResult> quickQuotes = getQuickQuote(
				RESOURCE_VARS,
				quickQuoteParams
		);

		logger.info("Quick Quote Result: " + quickQuotes);
		Map<String, BigDecimal> installmentMap = QuickQuoteUtils.getInstallmentAmountsByFrequency(quickQuotes);

		logger.info("Retrieved installment amounts: " + installmentMap);
		QuickQuoteUtils.addInstallmentRatingItems(installmentMap, quoteLocator, ratingItems);
	}

	private ResourceVariables getConfigurationVariables(ResourceSelector selector) {
		TableRecordFetcher<EnvironmentVariables> environmentVariableTable = selector.getTable(EnvironmentVariables.class);

		final String RATING_URL = environmentVariableTable
				.getRecord(EnvironmentVariables.makeKey("RATING_URL")).orElseThrow().value();

		final String CHANNEL_ID = environmentVariableTable
				.getRecord(EnvironmentVariables.makeKey("CHANNEL_ID")).orElseThrow().value();

		final String APPLICATION_ID = environmentVariableTable
				.getRecord(EnvironmentVariables.makeKey("APPLICATION_ID")).orElseThrow().value();

		final String CLIENT_ID = environmentVariableTable
				.getRecord(EnvironmentVariables.makeKey("CLIENT_ID")).orElseThrow().value();

		final String CLIENT_SECRET = environmentVariableTable
				.getRecord(EnvironmentVariables.makeKey("CLIENT_SECRET")).orElseThrow().value();

		final String RATING_MODEL = environmentVariableTable
				.getRecord(EnvironmentVariables.makeKey("RATING_MODEL")).orElseThrow().value();

		final String RATING_VERSION = environmentVariableTable
				.getRecord(EnvironmentVariables.makeKey("RATING_VERSION")).orElseThrow().value();

		final String CURRENCY = environmentVariableTable
				.getRecord(EnvironmentVariables.makeKey("CURRENCY")).orElseThrow().value();

		return new ResourceVariables(RATING_URL, CHANNEL_ID, APPLICATION_ID, CLIENT_ID, CLIENT_SECRET, RATING_MODEL, RATING_VERSION, CURRENCY);
	}


	private static RatingResult getRating(ResourceVariables resourceVariables, RatingDTO ratingDto) {
		try {
			RatingResult result = RatingService.getRating(
					resourceVariables.RATING_URL(),
					ratingDto,
					resourceVariables.CHANNEL_ID(),
					resourceVariables.APPLICATION_ID(),
					resourceVariables.CLIENT_ID(),
					resourceVariables.CLIENT_SECRET()
			);

			Map<String, RatingDTO.RiskItem> dtoRiskItemMap = RatingUtils.createRiskItemMap(ratingDto);
			RatingUtils.updateResultRiskItems(result, dtoRiskItemMap);
			RatingUtils.updateExtensionsRiskItems(result, dtoRiskItemMap);

			return result;

		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	private static List<QuickQuoteResult> getQuickQuote(ResourceVariables resourceVariables, List<QuickQuoteParams> params) {
		try {
			return QuickQuoteService.getQuickQuote(
					resourceVariables.RATING_URL(),
					params,
					resourceVariables.CHANNEL_ID(),
					resourceVariables.APPLICATION_ID(),
					resourceVariables.CLIENT_ID(),
					resourceVariables.CLIENT_SECRET()
			);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
	private static String getTransactionType(TransactionCategory transactionCategory) {
		List<TransactionCategory> endorsementTransactionCategories = List.of(
				TransactionCategory.change,
				TransactionCategory.aggregate,
				TransactionCategory.reinstatement
		);
		return (endorsementTransactionCategories.contains(transactionCategory)) ?
				EnumPolicyTransactionType.ENDORSEMENT.getName() : EnumPolicyTransactionType.RENEWAL.getName();
	}

	private List<RatingItem> getInstallmentRatings(Policy policy, Element segmentElement) {
		ULID segmentStaticLocator = segmentElement.staticLocator();
		ULID segmentLocator = segmentElement.locator();
		Collection<Element> elements = segmentElement.elements();
		Transaction latestTransaction = dataFetcher.getTransaction(policy.issuedTransactionLocator());
		TransactionPricing transactionPricing = dataFetcher.getTransactionPricing(latestTransaction.baseTransactionLocator().orElseThrow());

		List<RatingItem> ratingItems = RatingUtils.constructReinstatedRatingItems(
				transactionPricing, segmentStaticLocator, segmentLocator, elements
		);
		return ratingItems;
	}

	private List<Charge> getPastCarges(Policy policy) {
		List<String> relatedChargeTypes = List.of(
				ChargeType.expiringUnderwriterPremium.toString(),
				ChargeType.activeRenewalMultiplier.toString()
		);

		TransactionPricing transactionPricing = dataFetcher.getTransactionPricing(policy.issuedTransactionLocator());

		logger.info("latest transaction pricing: "  +transactionPricing.toString());
		List<Charge> pastCharges = transactionPricing.items().stream().toList();
		pastCharges = pastCharges.stream()
				.filter(charge -> relatedChargeTypes.contains(charge.chargeType()))
				.toList();

		logger.info(pastCharges.toString());
		return pastCharges;
	}
}