package com.socotra.deployment.customer;

import com.socotra.coremodel.*;
import com.socotra.deployment.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.Date;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

public class PreCommitPluginImpl implements PreCommitPlugin {

    private static final String AUX_DATA_LOCATOR = "CustomerIDAuxData";
    private static final Logger logger = LoggerFactory.getLogger(PreCommitPluginImpl.class);
    private final Clock clock;

    public PreCommitPluginImpl(Clock clock) {
        this.clock = clock;
    }

    public PreCommitPluginImpl() {
        this(Clock.systemDefaultZone());
    }

    @Override
    public PersonAccount preCommit(PersonAccountRequest request) {
        logger.debug("PersonAccountRequest preCommit input request: {}", request.toString());

        PersonAccount account = request.account();
        LocalDate birthday = account.data().personDOB();
		PersonAccount.PersonAccountData.PersonAccountDataBuilder accountDataBuilder = account.data().toBuilder();

        // Generate customer ID inside this class
        String firstName = account.data().personFirstName();
		String uniqueIdentifier;
		if (account.data().contactInformation() == null ||
			account.data().contactInformation().custEmailAddress() == null ||
			account.data().contactInformation().custEmailAddress().isEmpty()) {
			uniqueIdentifier = "NO-EMAIL-INDICATED-" + new Date().toString();

			if (account.data().contactInformation() == null) {
				accountDataBuilder.contactInformation(
					new ContactInformation().toBuilder()
						.addressLine1("Address Not Indicated")
					.build()
				);
			}
		} else {
			uniqueIdentifier = account.data().contactInformation().custEmailAddress().get(0);
		}
        String existingCustomerId = account.data().personCustomerId();

        String customerId;
        if (existingCustomerId != null && !existingCustomerId.isEmpty()) {
            customerId = existingCustomerId;
        } else {
            customerId = generateUniqueId(firstName, uniqueIdentifier);
            saveToAuxData(account.locator().toString(), customerId);
        }

        if (birthday != null) {
            Integer age = Period.between(birthday, (LocalDate.now(clock))).getYears();
            accountDataBuilder.personAge(age);
        }

		return account.toBuilder().data(
			accountDataBuilder.personCustomerId(customerId).build()
		).build();
    }

    @Override
    public OrganisationAccount preCommit(OrganisationAccountRequest request) {
        logger.debug("OrganisationAccountRequest preCommit input request: {}", request.toString());

        OrganisationAccount account = request.account();
		OrganisationAccount.OrganisationAccountData.OrganisationAccountDataBuilder accountDataBuilder = account.data().toBuilder();

        // Generate customer ID inside this class
        String orgName = account.data().organisationName();
		String uniqueIdentifier;
		if (account.data().contactInformation() == null ||
			account.data().contactInformation().custEmailAddress() == null ||
			account.data().contactInformation().custEmailAddress().isEmpty()) {
			uniqueIdentifier = "NO-EMAIL-INDICATED-" + new Date().toString();
			
			if (account.data().contactInformation() == null) {
				accountDataBuilder.contactInformation(
					new ContactInformation().toBuilder()
						.addressLine1("Address Not Indicated")
					.build()
				);
			}
		} else {
			uniqueIdentifier = account.data().contactInformation().custEmailAddress().get(0);
		}
        String existingCustomerId = account.data().organisationCustomerId();

        String customerId;
        if (existingCustomerId != null && !existingCustomerId.isEmpty()) {
            customerId = existingCustomerId;
        } else {
            customerId = generateUniqueId(orgName, uniqueIdentifier);
            saveToAuxData(account.locator().toString(), customerId);
        }

        return account.toBuilder().data(
			accountDataBuilder.organisationCustomerId(customerId).build()
		).build();
    }

    private static void saveToAuxData(String accountLocator, String customerId) {
        AuxDataSet auxDataSet = AuxDataSet.builder().key(customerId).value(accountLocator).uiType(UiType.normal).build();

        AuxDataSetCreateRequest auxDataSetCreateRequest = AuxDataSetCreateRequest.builder().addAuxData(auxDataSet).build();

        AuxDataService auxDataService = AuxDataService.getInstance();

        auxDataService.setAuxData(AUX_DATA_LOCATOR, auxDataSetCreateRequest);
    }

    private String generateCustomerId(String hashSuffix) {
        String prefix = "UAC";
        String timePart = String.valueOf(clock.millis());
        String timestampSuffix = timePart.substring(timePart.length() - 5);
        return prefix + timestampSuffix + hashSuffix;
    }

    private String get2DigitHash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes());
            return String.format("%02d", Byte.toUnsignedInt(digest[0]) % 100);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private String generateUniqueId(String firstName, String email) {
        List<String> allAuxDataKeys = getAllAuxDataKeys();
        logger.info("All Current IDs: " + allAuxDataKeys);

        String generatedId;
        String hashSuffix = get2DigitHash(firstName + email);
        do {
            generatedId = generateCustomerId(hashSuffix);

            String message;
            if (allAuxDataKeys.contains(generatedId)) {
                message = "Generated ID: " + generatedId + " already exists. Generating a new one.";
            } else {
                message = "Generated ID: " + generatedId;
            }

            logger.info(message);

        } while (allAuxDataKeys.contains(generatedId));

        return generatedId;
    }

    private List<String> getAllAuxDataKeys() {
        List<String> allAuxDataKeys = new ArrayList<>();
        int offset = 0;
        int count = 100;

        AuxDataKeysSet auxDataKeys;

        DataFetcher dataFetcher = DataFetcherFactory.get();
        do {
            auxDataKeys = dataFetcher.getAuxDataKeys(AUX_DATA_LOCATOR, offset, count);

            // Extract keys from the current AuxDataKeysSet
            List<String> keys = auxDataKeys.auxDataKeys().stream().map(AuxDataKey::key).toList();

            allAuxDataKeys.addAll(keys);
            offset += count; // Move to the next batch

        } while (auxDataKeys.auxDataKeys().size() == count);

        return allAuxDataKeys;
    }
}
