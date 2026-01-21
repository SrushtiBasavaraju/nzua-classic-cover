package com.socotra.deployment.customer;
import com.socotra.platform.tools.ULID;
import com.socotra.coremodel.*;
import com.socotra.deployment.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProductAccountValidationUtils {

	private static final Logger logger = LoggerFactory.getLogger(ProductAccountValidationUtils.class);

	// ========== EXPOSURE / COVERAGE VALIDATIONS ==========
	// -- ClassicCoverQuoteRequest --
	public static List<String> validateAccount(ULID accountLocator) {
		List<String> errors = new ArrayList<>();
		var account = DataExtractionUtils.fetchAccount(accountLocator);
		// logger.info("ACCOUNT --- " + account);
		// Guard Clause 
		if (account == null) {
			errors.add("404 - Account Not Found");
			return errors;
		}
		// Execution
		boolean isPerson = account instanceof PersonAccount;
		boolean isOrg = account instanceof OrganisationAccount;
		boolean isDirect = DataExtractionUtils.isAccountDirect(account);
		boolean isAccountBlacklist = false;
		boolean isPostalEmpty = false;
		boolean isPostalAccountFour = false;

		if (isPerson) {
			PersonAccount person = (PersonAccount) account;
			isAccountBlacklist = person.data().custAcctMgmtCustomerStatus().equals("Blacklist");
			if (person.data().contactInformation().addressPostCode() != null) {
				isPostalAccountFour = DataExtractionUtils.isPostCodeFour(person.data().contactInformation().addressPostCode());
			} else {
				isPostalAccountFour = true;
			}
			if (person.data().contactInformation().custEmailAddress() != null) {
				errors.addAll(ProductGenericValidationUtils.validateEmail(person.data().contactInformation().custEmailAddress()));
			}
			Integer personAge = person.data().personAge();
				if (personAge != null && personAge < 18) {
				String errMsg = "Account holder must be at least 18 years old to create a quote.";
				errors.add(errMsg);
				logger.debug(errMsg);
			}
			DistributionChannel distributionChannel = person.data().distributionChannel();
			ContactInformation contactInformation = person.data().contactInformation();
			errors.addAll(validateAccountAddress(distributionChannel, contactInformation));
		}
		
		if (isOrg) {
			OrganisationAccount org = (OrganisationAccount) account;
			isAccountBlacklist = org.data().custAcctMgmtCustomerStatus().equals("Blacklist");
			if (org.data().contactInformation().addressPostCode() != null) {
				isPostalAccountFour = DataExtractionUtils.isPostCodeFour(org.data().contactInformation().addressPostCode());
			} else {
				isPostalAccountFour = true;
			}
			if (org.data().contactInformation().custEmailAddress() != null) {
				errors.addAll(ProductGenericValidationUtils.validateEmail(org.data().contactInformation().custEmailAddress()));
			}
			DistributionChannel distributionChannel = org.data().distributionChannel();
			ContactInformation contactInformation = org.data().contactInformation();
			errors.addAll(validateAccountAddress(distributionChannel, contactInformation));
		}

		if (isDirect && !isPostalAccountFour) {
			String errMsg = "The postal code for the account must be exactly 4 digits.";
			errors.add(errMsg);
			logger.debug(errMsg);
		}

		if (isAccountBlacklist) {
			String errMsg = "The related account is Blacklisted";
			errors.add(errMsg);
			logger.debug(errMsg);
		}
		
		return errors;
	}

	/*
	* validateAccountAddress
	* Checks if:
	* - If address is valid
	* - Optional for Broker / Mandatory for Direct
	* Returns:
	* - List<String> of errors compiled based on checks above.
	*/
	public static List<String> validateAccountAddress(DistributionChannel distributionChannel, ContactInformation contactInformation) {
		List<String> errors = new ArrayList<>();
		boolean isDirect = "Direct".equals(distributionChannel.channel());
		// Logic only applies for Direct distributionChannel values; otherwise ignored.
		if (isDirect) {
			boolean isAddressLineNull = DataExtractionUtils.isStringNullOrEmpty(contactInformation.addressLine1());
			boolean isPostCodeNull = DataExtractionUtils.isStringNullOrEmpty(contactInformation.addressPostCode());
			boolean isCityRegionNull = DataExtractionUtils.isStringNullOrEmpty(contactInformation.addressCityRegion());
			if (isAddressLineNull) {
				errors.add("Address Line 1 is required for Direct accounts");
			}
			if (isPostCodeNull) {
				errors.add("Postal Code is required for Direct accounts");
			} else if (!DataExtractionUtils.isPostCodeFour(contactInformation.addressPostCode())) {
				errors.add("The postal code for the account must be exactly 4 digits.");
			}
			if (isCityRegionNull) {
				errors.add("City / Region is required for Direct accounts");
			}
		} else {
			boolean isPostCodeNull = DataExtractionUtils.isStringNullOrEmpty(contactInformation.addressPostCode());
			if (!isPostCodeNull && !DataExtractionUtils.isPostCodeFour(contactInformation.addressPostCode())) {
				errors.add("The postal code for the account must be exactly 4 digits.");
			}
		}
		return errors;
	}
}
