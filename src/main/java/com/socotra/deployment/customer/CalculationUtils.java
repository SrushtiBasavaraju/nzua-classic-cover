package com.socotra.deployment.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class CalculationUtils {
    private static final Logger logger = LoggerFactory.getLogger(CalculationUtils.class);

    public static BigDecimal calculateProRataMultiplier(LocalDate startDate, LocalDate endDate) {
        // Validate the input dates
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid start date or end date.");
        }

        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        // Calculate the Pro-Rata Multiplier
        BigDecimal daysBetweenBD = BigDecimal.valueOf(daysBetween);
        logger.info(String.valueOf(daysBetween) + " " + startDate.toString() + " and " + endDate.toString());
        BigDecimal divisor = BigDecimal.valueOf(365);

        return daysBetweenBD.divide(divisor, 10, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateUnderwriterCommissionAmount(BigDecimal underWriterPremium, BigDecimal underwriterCommissionRate) {
        BigDecimal finalRate = underwriterCommissionRate.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.valueOf(100)
                : underwriterCommissionRate;

        return underWriterPremium.multiply(finalRate.divide(new BigDecimal(100), 4, RoundingMode.HALF_UP));
    }

    public static BigDecimal calculateUnderwriterCommissionGST(BigDecimal underwriterCommissionAmount, BigDecimal rateGST) {
        return underwriterCommissionAmount.multiply(rateGST);
    }

    public static BigDecimal calculateNetPremium(BigDecimal underwriterPremium, BigDecimal underwriteCommissionAmount) {
        return underwriterPremium.subtract(underwriteCommissionAmount);
    }

    public static BigDecimal calculateInsurerGST(BigDecimal insurerNetPremium, BigDecimal fENZLevy, BigDecimal rateGST) {
        BigDecimal premiumAndLevy = insurerNetPremium.add(fENZLevy);
        return premiumAndLevy.multiply(rateGST);
    }

    public static BigDecimal calculateInsurerTotal(BigDecimal insurerNetPremium, BigDecimal fENZLevy, BigDecimal insurerGST) {
        List<BigDecimal> amounts = Arrays.asList(
                insurerNetPremium,
                fENZLevy,
                insurerGST
        );
        return amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal calculateBrokerageAmount(BigDecimal companyPremium, BigDecimal brokerageRate) {
        return companyPremium.multiply(brokerageRate);
    }

    public static BigDecimal calculateBrokerageGST(BigDecimal brokerageAmount, BigDecimal rateGST) {
        return brokerageAmount.multiply(rateGST);
    }

    public static BigDecimal calculateReferralPartnerAmount(BigDecimal companyPremium, BigDecimal referralPartnerCommissionRate) {
        return companyPremium.multiply(referralPartnerCommissionRate);
    }

    public static BigDecimal calculateReferralPartnreGST(BigDecimal referralPartnerAmount, BigDecimal rateGST) {
        return referralPartnerAmount.multiply(rateGST);
    }

    public static BigDecimal convertPercentageToBigDecimal(String percentage) {
        // Check if the input ends with '%' and remove it
        if (percentage.endsWith("%")) {
            try {
                // Parse the number and divide by 100
                BigDecimal value = new BigDecimal(percentage.substring(0, percentage.length() - 1));
                return value.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid percentage format: " + percentage);
            }
        } else {
            throw new IllegalArgumentException("Input must be a percentage (e.g., '10%')");
        }
    }

    public static QuoteDates getQuoteDates(Optional<Instant> quoteStartTime, Optional<Instant> quoteEndTime) {
        Instant now = Instant.now();
        Instant startTime = quoteStartTime.orElse(now);
        LocalDate startDate = TimeUtils.convertInstantToLocalDate(startTime);
        Instant endTime = (quoteEndTime != null)
                ? quoteEndTime.orElseThrow()
                : startTime.plus(Duration.ofDays(365)); // quote endTime can be default to null/optional
        LocalDate endDate = TimeUtils.convertInstantToLocalDate(endTime);
        return (QuoteDates) new QuoteDates(startDate, endDate);
    }

    public record QuoteDates(LocalDate startDate, LocalDate endDate) {
    }
}
