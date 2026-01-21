package com.socotra.deployment.customer;
import com.socotra.coremodel.*;
import com.socotra.deployment.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.Collection;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.Map;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProductGenericValidationUtils {

    private ProductGenericValidationUtils() {}
    private static final Logger logger = LoggerFactory.getLogger(ProductGenericValidationUtils.class);

	// ========== EXPOSURE FUNCTIONS ==========
	/*
	* validatePostalCode
	* Checks if:
	* - If postal code data is only 4 digits
	* Returns:
	* - List<String> of errors compiled based on checks above.
	*/
	public static List<String> validatePostalCode(Collection<Element> quoteElements) {
		List<String> errors = new ArrayList<>();
		
		List<Element> vehicleExposures = DataExtractionUtils.extractVehicleExposureElements(quoteElements);
		vehicleExposures.stream().forEach(exposure -> {
			Map<String, Object> vehicleDetails = (Map<String, Object>) exposure.data().get("vehicleDetails");
			Map<String, Object> vehicleStorage = (Map<String, Object>) vehicleDetails.get("vehicleStorage");
			String vehicleStoragePostCode = vehicleStorage.get("riskAddressPostcode").toString();
			if (!isPostalCodeFourDigits(vehicleStoragePostCode)) {
				errors.add("The postal code for vehicle storage must be exactly 4 digits.");
			}
		});
		
		List<Element> locationExposures = DataExtractionUtils.extractLocationExposureElements(quoteElements);
		locationExposures.stream()
			.forEach(locationExposure -> {
				Map<String, Object> addressObj = (Map<String, Object>) locationExposure.data().get("address");
				String locationPostcode = addressObj.get("postcode").toString();
				if (!isPostalCodeFourDigits(locationPostcode)) {
					errors.add(locationPostcode + " - Location postal code must exactly 4 digits.");
				}
			});
		return errors;
	}

	private static boolean isPostalCodeFourDigits(String code) {
		return code.matches("\\d{4}");
	}

	/*
	* validateEmail
	* Checks if:
	* - If email format is valid
	* Returns:
	* - List<String> of errors compiled based on checks above.
	*/
    public static List<String> validateEmail(List<String> emails) {
        List<String> errors = new ArrayList<>();

        // Check if all emails match the pattern
        boolean isEmailValid = emails.stream().allMatch(email -> email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"));

        if (!isEmailValid) {
            String errMsg = "The related account has an invalid Email Address.";
            errors.add(errMsg);
        }
        return errors;
    }
}
