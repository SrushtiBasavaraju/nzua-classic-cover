package com.socotra.deployment.customer.motorcyclecover;
import com.socotra.deployment.customer.*;
import com.socotra.platform.tools.ULID;
import com.socotra.coremodel.*;
import com.socotra.deployment.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MotorcycleValidationPluginImpl implements ValidationPlugin {

	private static final Logger logger = LoggerFactory.getLogger(MotorcycleValidationPluginImpl.class);

	// ========== QUOTE - EXPOSURE / COVERAGE VALIDATIONS ==========
	// NOTE: For whatever changes we need for quote, apply it to the Segment as well
	@Override
	public ValidationItem validate(MotorcycleCoverQuoteRequest request){

		List<String> errors = new ArrayList<>();
		ULID accountLocator = request.quote().accountLocator();        
		MotorcycleCoverQuote quote = request.quote();
		Collection<Element> quoteElements = quote.element().elements();

		// Compile All Quote Validation Errors Here
		errors.addAll(ProductAccountValidationUtils.validateAccount(accountLocator));
		errors.addAll(ProductGenericValidationUtils.validatePostalCode(quoteElements));
		errors.addAll(ProductVehicleValidationUtils.validateExposureVehicleCoverages(quoteElements));
		errors.addAll(ProductNamedDriversValidationUtils.validateNamedDrivers(quoteElements));

		// Build Errors if Otherwise return an empty validation item
		if (!errors.isEmpty()) {
			return ValidationItem.builder()
					.elementType(quote.type())
					.locator(quote.locator())
					.addErrors(errors)
					.build();
		}

		return ValidationPlugin.super.validate(request);
	}

	// ========== SEGMENT - EXPOSURE / COVERAGE VALIDATIONS ==========
	@Override
	public ValidationItem validate(MotorcycleCoverRequest request){

		List<String> errors = new ArrayList<>();
		ULID accountLocator = request.policy().accountLocator();        
		MotorcycleCoverSegment segment = request.segment().orElse(null);
		if (segment == null) {
			return ValidationPlugin.super.validate(request);
		}
		Collection<Element> segmentElements = segment.element().elements();

		// Compile All Quote Validation Errors Here
		errors.addAll(ProductAccountValidationUtils.validateAccount(accountLocator));
		errors.addAll(ProductGenericValidationUtils.validatePostalCode(segmentElements));
		errors.addAll(ProductVehicleValidationUtils.validateExposureVehicleCoverages(segmentElements));
		errors.addAll(ProductNamedDriversValidationUtils.validateNamedDrivers(segmentElements));

		// Build Errors if Otherwise return an empty validation item
		if (!errors.isEmpty()) {
			return ValidationItem.builder()
					.elementType(segment.type())
					.locator(segment.locator())
					.addErrors(errors)
				.build();
		}

		return ValidationPlugin.super.validate(request);
	}
}