package com.socotra.deployment.customer.classiccover;
import com.socotra.deployment.customer.*;

import com.socotra.coremodel.DocumentDataSnapshot;
import com.socotra.coremodel.Policy;
import com.socotra.coremodel.QuotePricing;
import com.socotra.coremodel.TransactionPricing;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.socotra.coremodel.*;
import com.socotra.deployment.DataFetcherFactory;
import com.socotra.deployment.RangeTableRecordFetcher;
import com.socotra.deployment.ResourceSelectorFactory;
import com.socotra.deployment.TableRecordFetcher;
import com.socotra.platform.tools.ULID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Clock;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static com.socotra.deployment.customer.InvoiceFilterUtils.policyInvoiceCharges;

public class ClassicDataSnapshotPluginImpl implements DocumentDataSnapshotPlugin {

    private static final ResourceSelectorFactory resourceSelectorFactory = ResourceSelectorFactory.getInstance();
    private static final Logger logger = LoggerFactory.getLogger(ClassicDataSnapshotPluginImpl.class);
    private final TableLookUpUtils tableLookUpUtils;

    public ClassicDataSnapshotPluginImpl() {
        this.tableLookUpUtils = new TableLookUpUtils(resourceSelectorFactory);
    }

    @Override
    public DocumentDataSnapshot dataSnapshot(ClassicCoverQuoteRequest request) {
        logger.info("Classic Document Data Snapshot Start --- " + request.config());
        var quote = request.quote();
        ULID accountLocator = request.quote().accountLocator();
        Object account = DataExtractionUtils.fetchAccount(accountLocator);
        String channel = null;

        if (account instanceof PersonAccount) {
            PersonAccount accountData = DataFetcherFactory.get().getAccount(accountLocator);
            channel = accountData.data().distributionChannel().channel();
        } else if (account instanceof OrganisationAccount) {
            OrganisationAccount accountData = DataFetcherFactory.get().getAccount(accountLocator);
            channel = accountData.data().distributionChannel().channel();
        }

        var pricing = DataFetcherFactory.get().getQuotePricing(quote.locator());
        SignatureMetaData signatureMetadata = quote.data().signatureMetaData();
        SignatureResult signatureData = null;

        if ("ClassicProposalForm".equals(request.config().name()) && signatureMetadata != null && !"type".equals(signatureMetadata.signatureType())) {
            logger.info("Fetching Signature from Frontend");
            if (signatureMetadata.signatureValue() != null) {
                signatureData = getSignature(signatureMetadata.signatureValue());
            }
        }

        var myMeta = new HashMap<String, Object>();
        myMeta.put("account", account);
        myMeta.put("pricing", pricing);
        myMeta.put("vehicleExposures", formatVehicleExposures(request, pricing));
        myMeta.put("partsAccessoriesExposures", formatPartsAccessoriesExposure(request, pricing));
        myMeta.put("trailerExposures", formatTrailerExposures(request, pricing));
        myMeta.put("signatureMetadata", signatureMetadata);
        myMeta.put("signatureData", signatureData);

        if ("ClassicQuoteSchedule".equals(request.config().name()) || "ClassicPreRenewal".equals(request.config().name())) {
            List<Map<String, String>> invoiceData;
            Map<ULID, Map<String, BigDecimal>> invoiceCharges = getInvoiceChargesDirect(pricing);
            Map<ULID, Map<String, String>> invoiceChargesFormatted = getInvoiceChargesFormattedDirect(pricing);

            logger.info("Fetching invoice Quote: {}", quote);
            logger.info("Fetching invoice CHARGES: {}", invoiceCharges);
            logger.info("Fetching invoice CHARGES FORMATTED: {}", invoiceChargesFormatted);

            invoiceData = policyInvoiceCharges(invoiceChargesFormatted, invoiceCharges, quote, channel);

            myMeta.put("invoiceData", invoiceData);
        }

        //Added function to wait for policy to ensure policy gets obtained by document
        if ("ClassicPolicySchedule".equals(request.config().name())
                || "CertificateOfCover".equals(request.config().name())) {
            ULID policyLocator = quote.policyLocator().orElse(quote.locator());
            var policy = waitForPolicy(policyLocator, 30, 1000);
            myMeta.put("policyDetails", policy);
        }

        return DocumentDataSnapshot.builder().metadata(myMeta).renderingData(quote).build();
    }

    @Override
    public DocumentDataSnapshot dataSnapshot(ClassicCoverRequest request) {
        logger.info("[Policy] Classic Document Data Snapshot Start ---", request.config());
        var policy = request.policy();
        ULID accountLocator = policy.accountLocator();
        Object account = DataExtractionUtils.fetchAccount(accountLocator);
        String channel = null;

        if (account instanceof PersonAccount) {
            PersonAccount accountData = DataFetcherFactory.get().getAccount(accountLocator);
            channel = accountData.data().distributionChannel().channel();
        } else if (account instanceof OrganisationAccount) {
            OrganisationAccount accountData = DataFetcherFactory.get().getAccount(accountLocator);
            channel = accountData.data().distributionChannel().channel();
        }

        var pricing = DataFetcherFactory.get().getTransactionPricing(request.transaction().locator());

        SignatureMetaData signatureMetadata = request.segment().orElseThrow().data().signatureMetaData();
        SignatureResult signatureData = null;

        if ("ClassicProposalForm".equals(request.config().name()) && signatureMetadata != null && !"type".equals(signatureMetadata.signatureType())) {
            logger.info("Fetching Signature from Frontend");
            if (signatureMetadata.signatureValue() != null) {
                signatureData = getSignature(signatureMetadata.signatureValue());
            }
        }

        var myMeta = new HashMap<String, Object>();
        myMeta.put("account", account);
        myMeta.put("pricing", pricing);
        myMeta.put("vehicleExposures", formatVehicleExposures(request, pricing));
        myMeta.put("partsAccessoriesExposures", formatPartsAccessoriesExposure(request, pricing));
        myMeta.put("trailerExposures", formatTrailerExposures(request, pricing));
        myMeta.put("signatureMetadata", signatureMetadata);
        myMeta.put("signatureData", signatureData);
        myMeta.put("policyDetails", policy);
        myMeta.put("segmentDetails", request.segment());
        myMeta.put("transactionDetails", request.transaction());

        if ("ClassicQuoteSchedule".equals(request.config().name()) || "ClassicPreRenewal".equals(request.config().name())) {
            List<Map<String, String>> invoiceData;
            Map<ULID, Map<String, BigDecimal>> invoiceCharges = getInvoiceChargesDirect(pricing);
            Map<ULID, Map<String, String>> invoiceChargesFormatted = getInvoiceChargesFormattedDirect(pricing);

            logger.info("Fetching invoice Segement: {}", request.segment().orElseThrow());
            logger.info("Fetching invoice CHARGES: {}", invoiceCharges);
            logger.info("Fetching invoice CHARGES FORMATTED: {}", invoiceChargesFormatted);

            invoiceData = policyInvoiceCharges(invoiceChargesFormatted, invoiceCharges, request.segment().orElseThrow(), channel);

            myMeta.put("invoiceData", invoiceData);
        }

        logger.info("[Policy] Classic Document Data Snapshot End ---");

        return DocumentDataSnapshot.builder().metadata(myMeta).renderingData(policy).build();
    }

    private List<Map<String, Object>> formatPartsAccessoriesExposure(ClassicCoverQuoteRequest request, QuotePricing pricing) {
        String[] partsAccessoriesFormatFields = {
                "data.accessoriesOptionalExtensionDetails.accessoriesSumInsured",
                "data.partsOptionalExtensionDetails.partsSumInsured"
        };

        Map<String, Map<String, String>> groupedCharges = getGroupedStandardExcess(pricing);
        List<Map<String, Object>> formattedDetails = DataCurrencyFormatter.formatObjects(request.quote().partsAccessoriesLocationExposures(), partsAccessoriesFormatFields, 0);

        formattedDetails.forEach(exposure -> {
            Map<String, Object> element = (Map<String, Object>) exposure.get("element");
            Object locatorObj = element.get("locator");
            String locator = locatorObj.toString();
            Map<String, Object> data = (Map<String, Object>) exposure.get("data");
            String insurerShortName = (String) data.get("insurerShortName");
            if (locator != null && groupedCharges.containsKey(locator)) {
                if (data != null) {
                    data.put("standardExcess", groupedCharges.get(locator).get("standardExcess"));
                }
            }
            if (insurerShortName != null) {
                data.put("insurerInformation", tableLookUpUtils.getInsurerInformation(insurerShortName));
            }
        });

        return formattedDetails;
    }

    private List<Map<String, Object>> formatVehicleExposures(ClassicCoverQuoteRequest request, QuotePricing pricing) {
        String[] vehicleExposuresFormatFields = {
                "data.vehicleDetails.sumInsured",
                "data.vehicleDetails.theftExcess"
        };

        Map<String, Map<String, String>> groupedCharges = getGroupedStandardExcess(pricing);
        List<Map<String, Object>> formattedDetails = DataCurrencyFormatter.formatObjects(request.quote().classicVehicleExposures(), vehicleExposuresFormatFields, 0);

        formattedDetails.forEach(exposure -> {
            Map<String, Object> element = (Map<String, Object>) exposure.get("element");
            Object locatorObj = element.get("locator");
            String locator = locatorObj.toString();
            Map<String, Object> data = (Map<String, Object>) exposure.get("data");
            Map<String, Object> vehicleDetails = (Map<String, Object>) data.get("vehicleDetails");
            String insurerShortName = (String) data.get("insurerShortName");
            if (locator != null && groupedCharges.containsKey(locator)) {
                if (data != null) {
                    if (vehicleDetails != null) {
                        vehicleDetails.put("standardExcess", groupedCharges.get(locator).get("standardExcess"));
                    }
                }
            }
            if (insurerShortName != null && vehicleDetails != null) {
                vehicleDetails.put("insurerInformation", tableLookUpUtils.getInsurerInformation(insurerShortName));
            }
        });

        return formattedDetails;
    }

    private List<Map<String, Object>> formatTrailerExposures(ClassicCoverQuoteRequest request, QuotePricing pricing) {
        String[] trailerExposuresFormatFields = {
                "data.trailerSumInsured",};

        Map<String, Map<String, String>> groupedCharges = getGroupedStandardExcess(pricing);
        List<Map<String, Object>> formattedDetails = DataCurrencyFormatter.formatObjects(request.quote().trailerExposures(), trailerExposuresFormatFields, 0);

        formattedDetails.forEach(exposure -> {
            Map<String, Object> element = (Map<String, Object>) exposure.get("element");
            Object locatorObj = element.get("locator");
            String locator = locatorObj.toString();
            Map<String, Object> data = (Map<String, Object>) exposure.get("data");
            String insurerShortName = (String) data.get("insurerShortName");
            if (locator != null && groupedCharges.containsKey(locator)) {
                if (data != null) {
                    data.put("standardExcess", groupedCharges.get(locator).get("standardExcess"));
                }
            }
            if (insurerShortName != null) {
                data.put("insurerInformation", tableLookUpUtils.getInsurerInformation(insurerShortName));
            }
        });

        return formattedDetails;
    }

    private List<Map<String, Object>> formatPartsAccessoriesExposure(ClassicCoverRequest request, TransactionPricing pricing) {
        String[] partsAccessoriesFormatFields = {
                "data.accessoriesOptionalExtensionDetails.accessoriesSumInsured",
                "data.partsOptionalExtensionDetails.partsSumInsured"
        };

        Map<String, Map<String, String>> groupedCharges = getGroupedStandardExcess(pricing);
        List<Map<String, Object>> formattedDetails = DataCurrencyFormatter.formatObjects(request.segment().orElseThrow().partsAccessoriesLocationExposures(), partsAccessoriesFormatFields, 0);

        formattedDetails.forEach(exposure -> {
            Map<String, Object> element = (Map<String, Object>) exposure.get("element");
            Object locatorObj = element.get("locator");
            String locator = locatorObj.toString();
            Map<String, Object> data = (Map<String, Object>) exposure.get("data");
            String insurerShortName = (String) data.get("insurerShortName");
            if (locator != null && groupedCharges.containsKey(locator)) {
                if (data != null) {
                    data.put("standardExcess", groupedCharges.get(locator).get("standardExcess"));
                }
            }
            if (insurerShortName != null) {
                data.put("insurerInformation", tableLookUpUtils.getInsurerInformation(insurerShortName));
            }
        });

        return formattedDetails;
    }

    private List<Map<String, Object>> formatVehicleExposures(ClassicCoverRequest request, TransactionPricing pricing) {
        String[] vehicleExposuresFormatFields = {
                "data.vehicleDetails.sumInsured",
                "data.vehicleDetails.theftExcess"
        };

        Map<String, Map<String, String>> groupedCharges = getGroupedStandardExcess(pricing);
        List<Map<String, Object>> formattedDetails = DataCurrencyFormatter.formatObjects(request.segment().orElseThrow().classicVehicleExposures(), vehicleExposuresFormatFields, 0);

        formattedDetails.forEach(exposure -> {
            Map<String, Object> element = (Map<String, Object>) exposure.get("element");
            Object locatorObj = element.get("locator");
            String locator = locatorObj.toString();
            Map<String, Object> data = (Map<String, Object>) exposure.get("data");
            Map<String, Object> vehicleDetails = (Map<String, Object>) data.get("vehicleDetails");
            String insurerShortName = (String) data.get("insurerShortName");
            if (locator != null && groupedCharges.containsKey(locator)) {
                if (data != null) {
                    if (vehicleDetails != null) {
                        vehicleDetails.put("standardExcess", groupedCharges.get(locator).get("standardExcess"));
                    }
                }
            }
            if (insurerShortName != null && vehicleDetails != null) {
                vehicleDetails.put("insurerInformation", tableLookUpUtils.getInsurerInformation(insurerShortName));
            }
        });

        return formattedDetails;
    }

    private List<Map<String, Object>> formatTrailerExposures(ClassicCoverRequest request, TransactionPricing pricing) {
        String[] trailerExposuresFormatFields = {
                "data.trailerSumInsured",};

        Map<String, Map<String, String>> groupedCharges = getGroupedStandardExcess(pricing);
        List<Map<String, Object>> formattedDetails = DataCurrencyFormatter.formatObjects(request.segment().orElseThrow().trailerExposures(), trailerExposuresFormatFields, 0);

        formattedDetails.forEach(exposure -> {
            Map<String, Object> element = (Map<String, Object>) exposure.get("element");
            Object locatorObj = element.get("locator");
            String locator = locatorObj.toString();
            Map<String, Object> data = (Map<String, Object>) exposure.get("data");
            String insurerShortName = (String) data.get("insurerShortName");
            if (locator != null && groupedCharges.containsKey(locator)) {
                if (data != null) {
                    data.put("standardExcess", groupedCharges.get(locator).get("standardExcess"));
                }
            }
            if (insurerShortName != null) {
                data.put("insurerInformation", tableLookUpUtils.getInsurerInformation(insurerShortName));
            }
        });

        return formattedDetails;
    }

    private static Map<String, Map<String, String>> getGroupedStandardExcess(QuotePricing pricing) {
        NumberFormat usFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        usFormatter.setMaximumFractionDigits(0);
        usFormatter.setMinimumFractionDigits(0);

        return pricing.items().stream()
                .filter(charge -> charge.chargeType().contains("standardExcess"))
                .collect(Collectors.groupingBy(
                        item -> item.elementLocator().toString(),
                        Collectors.toMap(
                                item -> item.chargeType(),
                                item -> usFormatter.format(item.amount()).toString())
                ));
    }

    private static Map<String, Map<String, String>> getGroupedStandardExcess(TransactionPricing pricing) {
        NumberFormat usFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        usFormatter.setMaximumFractionDigits(0);
        usFormatter.setMinimumFractionDigits(0);

        return pricing.items().stream()
                .filter(charge -> charge.chargeType().contains("standardExcess"))
                .collect(Collectors.groupingBy(
                        item -> item.elementLocator().toString(),
                        Collectors.toMap(
                                item -> item.chargeType(),
                                item -> usFormatter.format(item.amount()).toString())
                ));
    }

    private Policy waitForPolicy(ULID policyLocator, int maxAttempts, long delayMillis) {
        Policy policy = null;
        int attempts = 0;

        while (attempts < maxAttempts) {
            logger.info("Attempt " + attempts + " - Checking policy...");
            policy = DataFetcherFactory.get().getPolicy(policyLocator);
            if (policy != null && policy.policyNumber().isPresent()) {
                logger.info("Policy ready on attempt " + attempts);
                return policy;
            }

            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.info("Interrupted while waiting for policy" + e);
            }

            attempts++;
        }

        throw new RuntimeException("Policy not available after " + maxAttempts + " attempts");
    }

    private static Map<String, String> getConfigurationVariables() {
        TableRecordFetcher<EnvironmentVariables> envTable = resourceSelectorFactory.getSelector(Instant.now())
                .getTable(EnvironmentVariables.class);

        return Map.of(
                "SIGNATURE_URL", envTable.getRecord(EnvironmentVariables.makeKey("SIGNATURE_URL")).orElseThrow().value(),
                "SIGNATURE_API_KEY", envTable.getRecord(EnvironmentVariables.makeKey("SIGNATURE_API_KEY")).orElseThrow().value()
        );
    }

    private static SignatureResult getSignature(String publicId) {
        logger.info("Signature Start ---");
        Map<String, String> envVars = getConfigurationVariables();
        try {
            return SignatureService.getSignature(
                    envVars.get("SIGNATURE_URL"),
                    envVars.get("SIGNATURE_API_KEY"),
                    List.of(publicId)
            );
        } catch (Exception e) {
            logger.error("Failed to fetch signature for publicId=" + publicId, e);
            return null;
        }
    }

    private static Map<ULID, Map<String, String>> getInvoiceChargesFormattedDirect(QuotePricing pricing){
        NumberFormat usFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        usFormatter.setMaximumFractionDigits(2);
        return  pricing.items().stream()
                .filter(charge -> charge.chargeType().contains("invoice")
                        || charge.chargeType().equals("fENZLevy")
                        || charge.chargeType().contains("fENZLevyTotal")
                        || charge.chargeType().contains("brokerageAmountTotal")
                        || charge.chargeType().contains("brokerageGSTTotal"))

                .collect(Collectors.groupingBy(
                        item -> item.elementLocator(),
                        Collectors.toMap(
                                item -> item.chargeType(),
                                item -> usFormatter.format(item.amount()).toString()
                        )
                ));
    }

    private static Map<ULID, Map<String, String>> getInvoiceChargesFormattedDirect(TransactionPricing pricing){
        NumberFormat usFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        usFormatter.setMaximumFractionDigits(2);
        return  pricing.items().stream()
                .filter(charge -> charge.chargeType().contains("invoice")
                        || charge.chargeType().equals("fENZLevy")
                        || charge.chargeType().contains("fENZLevyTotal")
                        || charge.chargeType().contains("brokerageAmountTotal")
                        || charge.chargeType().contains("brokerageGSTTotal"))

                .collect(Collectors.groupingBy(
                        item -> item.elementLocator(),
                        Collectors.toMap(
                                item -> item.chargeType(),
                                item -> usFormatter.format(item.amount()).toString()
                        )
                ));
    }

    private static Map<ULID, Map<String, BigDecimal>> getInvoiceChargesDirect(QuotePricing pricing){
        NumberFormat usFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        usFormatter.setMaximumFractionDigits(2);
        return  pricing.items().stream()
                .filter(charge -> charge.chargeType().contains("invoice")
                        || charge.chargeType().equals("fENZLevy")
                        || charge.chargeType().contains("fENZLevyTotal")
                        || charge.chargeType().contains("brokerageAmountTotal")
                        || charge.chargeType().contains("brokerageGSTTotal"))
                .collect(Collectors.groupingBy(
                        item -> item.elementLocator(),
                        Collectors.toMap(
                                item -> item.chargeType(),
                                item -> item.amount()
                        )
                ));
    }

    private static Map<ULID, Map<String, BigDecimal>> getInvoiceChargesDirect(TransactionPricing pricing){
        NumberFormat usFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        usFormatter.setMaximumFractionDigits(2);
        return  pricing.items().stream()
                .filter(charge -> charge.chargeType().contains("invoice")
                        || charge.chargeType().equals("fENZLevy")
                        || charge.chargeType().contains("fENZLevyTotal")
                        || charge.chargeType().contains("brokerageAmountTotal")
                        || charge.chargeType().contains("brokerageGSTTotal"))
                .collect(Collectors.groupingBy(
                        item -> item.elementLocator(),
                        Collectors.toMap(
                                item -> item.chargeType(),
                                item -> item.amount()
                        )
                ));
    }
}
