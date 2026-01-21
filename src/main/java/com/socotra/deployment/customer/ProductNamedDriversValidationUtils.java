package com.socotra.deployment.customer;
import com.socotra.coremodel.*;
import com.socotra.deployment.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProductNamedDriversValidationUtils {

	private ProductNamedDriversValidationUtils() {}
	private static final Logger logger = LoggerFactory.getLogger(ProductNamedDriversValidationUtils.class);

	/*
	 * validateNamedDrivers
	 * Checks if:
	 * - If named drivers are valid under vehicle details
	 * - If named drivers are at least 16 years old
	 * Returns:
	 * - List<String> of errors compiled based on checks above.
	 */
	public static List<String> validateNamedDrivers(Collection<Element> quoteElements){
		List<String> errors = new ArrayList<>();
		LocalDate today = LocalDate.now();

		List<NamedDriverDetails> drivers = DataExtractionUtils.extractNamedDriversAsList(quoteElements);
		if (!drivers.isEmpty()) {
			for (NamedDriverDetails driver : drivers) {
				int age = Period.between(driver.vehicleDriverDOB(), today).getYears();
				if (age < 16) {
					errors.add("Driver " + driver.vehicleDriverFirstName() + " " + driver.vehicleDriverLastName() + " does not meet the minimum legal age requirement.");
				}
			}
		}
		return errors;
	}


}
