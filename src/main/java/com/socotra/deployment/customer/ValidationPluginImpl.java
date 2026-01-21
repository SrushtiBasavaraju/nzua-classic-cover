package com.socotra.deployment.customer;

import com.socotra.coremodel.*;
import com.socotra.deployment.*;

import java.time.*;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ValidationPluginImpl implements ValidationPlugin {

    private static final Logger logger = LoggerFactory.getLogger(ValidationPluginImpl.class);

    // ========== ACCOUNT VALIDATIONS ==========
    // -- PersonAccount --
    @Override
    public ValidationItem validate(PersonAccountRequest request) {
        List<String> errors = new ArrayList<>();

        PersonAccount account = request.account();

        logger.debug(account.toString());

        LocalDate birthday = account.data().personDOB();
        boolean isLegal = Period.between(birthday, LocalDate.now()).getYears() >= 18;
        // CC-743 - Made phone and email optional altogether (keeping this code just in case)
        // boolean isPhoneNumberMissing = account.data().contactInformation().custPhoneNumber() == null
        //         || account.data().contactInformation().custPhoneNumber().isEmpty();
        // boolean isEmailAddressMissing = account.data().contactInformation().custEmailAddress() == null
        //         || account.data().contactInformation().custEmailAddress().isEmpty();

        // if (isPhoneNumberMissing && isEmailAddressMissing) {
        //     String errMsg = "Account should have a phone number and/or email.";
        //     errors.add(errMsg);
        //     logger.debug(errMsg);
        // }

        if (!isLegal) {
            String errMsg = "Account holder must be at least 18 years old.";
            errors.add(errMsg);
            logger.debug(errMsg);
        }
		
		DistributionChannel distributionChannel = account.data().distributionChannel();
		ContactInformation contactInformation = account.data().contactInformation();
		errors.addAll(ProductAccountValidationUtils.validateAccountAddress(distributionChannel, contactInformation));

        if (!errors.isEmpty()) {
            return ValidationItem.builder()
                    .elementType(account.type())
                    .locator(account.locator())
                    .addErrors(errors)
                    .build();
        }
        return ValidationPlugin.super.validate(request);
    }

    // -- OrganisationAccount --
    @Override
    public ValidationItem validate(OrganisationAccountRequest request) {
        List<String> errors = new ArrayList<>();

        OrganisationAccount account = request.account();

        logger.debug(account.toString());

        // Check if both phone number and email address are missing
        boolean isPhoneNumberMissing = account.data().contactInformation().custPhoneNumber() == null
                || account.data().contactInformation().custPhoneNumber().isEmpty();
        boolean isEmailAddressMissing = account.data().contactInformation().custEmailAddress() == null
                || account.data().contactInformation().custEmailAddress().isEmpty();

        if (isPhoneNumberMissing && isEmailAddressMissing) {
            errors.add("Account should have a phone number and/or email.");
        }
		
		DistributionChannel distributionChannel = account.data().distributionChannel();
		ContactInformation contactInformation = account.data().contactInformation();
		errors.addAll(ProductAccountValidationUtils.validateAccountAddress(distributionChannel, contactInformation));

        if (!errors.isEmpty()) {
            return ValidationItem.builder()
                    .elementType(account.type())
                    .locator(account.locator())
                    .addErrors(errors)
                    .build();
        }
        return ValidationPlugin.super.validate(request);
    }
}
