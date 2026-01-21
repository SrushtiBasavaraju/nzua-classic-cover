package com.socotra.deployment.customer;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuickQuoteParams {

    private String quoteId;
    private BigDecimal financedAmount;
    private String frequencyOfInstalments;
    private Integer numberOfInstalments;
    private String customerType;
    private String creditor = "classic"; // default value
    private String firstInstalmentDate;

    private static final Logger logger = LoggerFactory.getLogger(QuickQuoteParams.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final JavaTimeModule timeModule = new JavaTimeModule();

    // Default constructor
    public QuickQuoteParams() {
    }

    // Constructor with all parameters
    public QuickQuoteParams(String quoteId, BigDecimal financedAmount, String frequencyOfInstalments,
                            Integer numberOfInstalments, String customerType, String creditor,
                            String firstInstalmentDate) {
        this.quoteId = quoteId;
        this.financedAmount = financedAmount;
        this.frequencyOfInstalments = frequencyOfInstalments;
        this.numberOfInstalments = numberOfInstalments;
        this.customerType = customerType;
        this.creditor = creditor != null ? creditor : "classic";
        this.firstInstalmentDate = firstInstalmentDate;
    }

    // Constructor without creditor (uses default)
    public QuickQuoteParams(String quoteId, BigDecimal financedAmount, String frequencyOfInstalments,
                            Integer numberOfInstalments, String customerType, String firstInstalmentDate) {
        this.quoteId = quoteId;
        this.financedAmount = financedAmount;
        this.frequencyOfInstalments = frequencyOfInstalments;
        this.numberOfInstalments = numberOfInstalments;
        this.customerType = customerType;
        this.creditor = "classic";
        this.firstInstalmentDate = firstInstalmentDate;
    }

    // Getters
    public String getQuoteId() {
        return quoteId;
    }

    public BigDecimal getFinancedAmount() {
        return financedAmount;
    }

    public String getFrequencyOfInstalments() {
        return frequencyOfInstalments;
    }

    public Integer getNumberOfInstalments() {
        return numberOfInstalments;
    }

    public String getCustomerType() {
        return customerType;
    }

    public String getCreditor() {
        return creditor;
    }

    public String getFirstInstalmentDate() {
        return firstInstalmentDate;
    }

    // Setters
    public void setQuoteId(String quoteId) {
        this.quoteId = quoteId;
    }

    public void setFinancedAmount(BigDecimal financedAmount) {
        this.financedAmount = financedAmount;
    }

    public void setFrequencyOfInstalments(String frequencyOfInstalments) {
        this.frequencyOfInstalments = frequencyOfInstalments;
    }

    public void setNumberOfInstalments(Integer numberOfInstalments) {
        this.numberOfInstalments = numberOfInstalments;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public void setCreditor(String creditor) {
        this.creditor = creditor != null ? creditor : "classic";
    }

    public void setFirstInstalmentDate(String firstInstalmentDate) {
        this.firstInstalmentDate = firstInstalmentDate;
    }

    @Override
    public String toString() {
        return "QuickQuoteParams{" +
                "quoteId='" + quoteId + '\'' +
                ", financedAmount=" + financedAmount +
                ", frequencyOfInstalments='" + frequencyOfInstalments + '\'' +
                ", numberOfInstalments=" + numberOfInstalments +
                ", customerType='" + customerType + '\'' +
                ", creditor='" + creditor + '\'' +
                ", firstInstalmentDate='" + firstInstalmentDate + '\'' +
                '}';
    }
}