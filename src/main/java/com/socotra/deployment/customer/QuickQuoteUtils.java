package com.socotra.deployment.customer;

import com.socotra.coremodel.RatingItem;
import com.socotra.platform.tools.ULID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuickQuoteUtils {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final Logger logger = LoggerFactory.getLogger(QuickQuoteUtils.class);


    public static List<QuickQuoteParams> constructQuickQuote(String quoteLocator, BigDecimal financedAmount, LocalDate firstPaymentDate, String accountType) {
        String firstInstalmentDate = firstPaymentDate.format(DATE_FORMATTER);
        List<QuickQuoteParams> quickQuoteParams = new ArrayList<>();

        Object[][] options = {
                {"monthly", 12},
                {"weekly", 52},
                {"fortnightly", 26},
                {"quarterly", 4}
        };

        for (Object[] option : options) {
            String frequency = (String) option[0];
            Integer term = (Integer) option[1];
            quickQuoteParams.add(new QuickQuoteParams(
                    quoteLocator,
                    financedAmount,
                    frequency,
                    term,
                    accountType,
                    firstInstalmentDate
            ));
        }

        return quickQuoteParams;
    }

    public static BigDecimal getInvoicePremiumTotal(List<RatingItem> ratingItems) {
        return ratingItems.stream()
                .filter(item -> item.chargeType().equals(ChargeType.invoicePremiumTotal))
                .map(item -> item.rate().orElse(BigDecimal.ZERO)
                        .multiply(new BigDecimal("365")))
                .findAny()
                .orElseThrow(() -> new IllegalArgumentException("No matching items found"));
    }

    public static Map<String, BigDecimal> getInstallmentAmountsByFrequency(List<QuickQuoteResult> quickQuotes) {
        Map<String, BigDecimal> map = new HashMap<>();

        for (QuickQuoteResult quote : quickQuotes) {
            if (quote.getFrequencyOfInstalments() != null &&
                    quote.getPaymentSchedule() != null &&
                    quote.getPaymentSchedule().getInstalmentAmount() != null) {

                map.put(
                        quote.getFrequencyOfInstalments(),
                        quote.getPaymentSchedule().getInstalmentAmount()
                );
            }
        }

        return map;
    }

    public static void addInstallmentRatingItems(
            Map<String, BigDecimal> installmentMap,
            ULID quoteLocator,
            List<RatingItem> ratingItems
    ) {
        Map<String, ChargeType> chargeTypeMap = Map.of(
                "monthly", ChargeType.fundingMonthlyAmount,
                "weekly", ChargeType.fundingWeeklyAmount,
                "fortnightly", ChargeType.fundingFortnightlyAmount,
                "quarterly", ChargeType.fundingQuarterlyAmount
        );

        chargeTypeMap.forEach((key, chargeType) -> {
            BigDecimal value = installmentMap.get(key);
            if (value != null) {
                ratingItems.add(
                        RatingItem.builder()
                                .elementLocator(quoteLocator)
                                .chargeType(chargeType)
                                .amount(value)
                                .tag("Policy")
                                .build()
                );
            }
        });
    }

}
