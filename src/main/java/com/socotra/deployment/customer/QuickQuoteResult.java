package com.socotra.deployment.customer;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuickQuoteResult {

    private String quoteId;
    private String customerType;
    private String frequencyOfInstalments;
    private Integer numberOfInstalments;
    private String quoteStatusMessage;
    private PaymentSchedule paymentSchedule;
    private Rates rates;
    private Dates dates;

    private static final Logger logger = LoggerFactory.getLogger(QuickQuoteResult.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final JavaTimeModule timeModule = new JavaTimeModule();

    // Default constructor
    public QuickQuoteResult() {
    }

    // Constructor with all parameters
    public QuickQuoteResult(String quoteId, String customerType, String frequencyOfInstalments,
                            Integer numberOfInstalments, String quoteStatusMessage,
                            PaymentSchedule paymentSchedule, Rates rates, Dates dates) {
        this.quoteId = quoteId;
        this.customerType = customerType;
        this.frequencyOfInstalments = frequencyOfInstalments;
        this.numberOfInstalments = numberOfInstalments;
        this.quoteStatusMessage = quoteStatusMessage;
        this.paymentSchedule = paymentSchedule;
        this.rates = rates;
        this.dates = dates;
    }

    // Getters
    public String getQuoteId() {
        return quoteId;
    }

    public String getCustomerType() {
        return customerType;
    }

    public String getFrequencyOfInstalments() {
        return frequencyOfInstalments;
    }

    public Integer getNumberOfInstalments() {
        return numberOfInstalments;
    }

    public String getQuoteStatusMessage() {
        return quoteStatusMessage;
    }

    public PaymentSchedule getPaymentSchedule() {
        return paymentSchedule;
    }

    public Rates getRates() {
        return rates;
    }

    public Dates getDates() {
        return dates;
    }

    // Setters
    public void setQuoteId(String quoteId) {
        this.quoteId = quoteId;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public void setFrequencyOfInstalments(String frequencyOfInstalments) {
        this.frequencyOfInstalments = frequencyOfInstalments;
    }

    public void setNumberOfInstalments(Integer numberOfInstalments) {
        this.numberOfInstalments = numberOfInstalments;
    }

    public void setQuoteStatusMessage(String quoteStatusMessage) {
        this.quoteStatusMessage = quoteStatusMessage;
    }

    public void setPaymentSchedule(PaymentSchedule paymentSchedule) {
        this.paymentSchedule = paymentSchedule;
    }

    public void setRates(Rates rates) {
        this.rates = rates;
    }

    public void setDates(Dates dates) {
        this.dates = dates;
    }

    @Override
    public String toString() {
        return "QuickQuote{" +
                "quoteId='" + quoteId + '\'' +
                ", customerType='" + customerType + '\'' +
                ", frequencyOfInstalments='" + frequencyOfInstalments + '\'' +
                ", numberOfInstalments=" + numberOfInstalments +
                ", quoteStatusMessage='" + quoteStatusMessage + '\'' +
                ", paymentSchedule=" + paymentSchedule +
                ", rates=" + rates +
                ", dates=" + dates +
                '}';
    }

    // Inner class for PaymentSchedule
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class PaymentSchedule {

        private BigDecimal financedAmount;
        private BigDecimal instalmentAmount;
        private BigDecimal interestAmount;
        private BigDecimal totalRepayableAmount;
        private BigDecimal totalCostOfCredit;
        private BigDecimal applicationFee;

        public PaymentSchedule() {
        }

        public PaymentSchedule(BigDecimal financedAmount, BigDecimal instalmentAmount,
                               BigDecimal interestAmount, BigDecimal totalRepayableAmount,
                               BigDecimal totalCostOfCredit, BigDecimal applicationFee) {
            this.financedAmount = financedAmount;
            this.instalmentAmount = instalmentAmount;
            this.interestAmount = interestAmount;
            this.totalRepayableAmount = totalRepayableAmount;
            this.totalCostOfCredit = totalCostOfCredit;
            this.applicationFee = applicationFee;
        }

        // Getters
        public BigDecimal getFinancedAmount() {
            return financedAmount;
        }

        public BigDecimal getInstalmentAmount() {
            return instalmentAmount;
        }

        public BigDecimal getInterestAmount() {
            return interestAmount;
        }

        public BigDecimal getTotalRepayableAmount() {
            return totalRepayableAmount;
        }

        public BigDecimal getTotalCostOfCredit() {
            return totalCostOfCredit;
        }

        public BigDecimal getApplicationFee() {
            return applicationFee;
        }

        // Setters
        public void setFinancedAmount(BigDecimal financedAmount) {
            this.financedAmount = financedAmount;
        }

        public void setInstalmentAmount(BigDecimal instalmentAmount) {
            this.instalmentAmount = instalmentAmount;
        }

        public void setInterestAmount(BigDecimal interestAmount) {
            this.interestAmount = interestAmount;
        }

        public void setTotalRepayableAmount(BigDecimal totalRepayableAmount) {
            this.totalRepayableAmount = totalRepayableAmount;
        }

        public void setTotalCostOfCredit(BigDecimal totalCostOfCredit) {
            this.totalCostOfCredit = totalCostOfCredit;
        }

        public void setApplicationFee(BigDecimal applicationFee) {
            this.applicationFee = applicationFee;
        }

        @Override
        public String toString() {
            return "PaymentSchedule{" +
                    "financedAmount=" + financedAmount +
                    ", instalmentAmount=" + instalmentAmount +
                    ", interestAmount=" + interestAmount +
                    ", totalRepayableAmount=" + totalRepayableAmount +
                    ", totalCostOfCredit=" + totalCostOfCredit +
                    ", applicationFee=" + applicationFee +
                    '}';
        }
    }

    // Inner class for Rates
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Rates {

        private BigDecimal flatRate;
        private BigDecimal annualPercentageRate;

        public Rates() {
        }

        public Rates(BigDecimal flatRate, BigDecimal annualPercentageRate) {
            this.flatRate = flatRate;
            this.annualPercentageRate = annualPercentageRate;
        }

        // Getters
        public BigDecimal getFlatRate() {
            return flatRate;
        }

        public BigDecimal getAnnualPercentageRate() {
            return annualPercentageRate;
        }

        // Setters
        public void setFlatRate(BigDecimal flatRate) {
            this.flatRate = flatRate;
        }

        public void setAnnualPercentageRate(BigDecimal annualPercentageRate) {
            this.annualPercentageRate = annualPercentageRate;
        }

        @Override
        public String toString() {
            return "Rates{" +
                    "flatRate=" + flatRate +
                    ", annualPercentageRate=" + annualPercentageRate +
                    '}';
        }
    }

    // Inner class for Dates
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Dates {

        private LocalDateTime loanStartDate;
        private LocalDateTime finalInstalmentDate;

        // Default constructor
        public Dates() {
        }

        // Constructor with all parameters
        public Dates(LocalDateTime loanStartDate, LocalDateTime finalInstalmentDate) {
            this.loanStartDate = loanStartDate;
            this.finalInstalmentDate = finalInstalmentDate;
        }

        // Getters
        public LocalDateTime getLoanStartDate() {
            return loanStartDate;
        }

        public LocalDateTime getFinalInstalmentDate() {
            return finalInstalmentDate;
        }

        // Setters
        public void setLoanStartDate(LocalDateTime loanStartDate) {
            this.loanStartDate = loanStartDate;
        }

        public void setFinalInstalmentDate(LocalDateTime finalInstalmentDate) {
            this.finalInstalmentDate = finalInstalmentDate;
        }

        @Override
        public String toString() {
            return "Dates{" +
                    "loanStartDate=" + loanStartDate +
                    ", finalInstalmentDate=" + finalInstalmentDate +
                    '}';
        }
    }
}