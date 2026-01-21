package com.socotra.deployment.customer;

import com.socotra.coremodel.InvoiceDetails;
import com.socotra.coremodel.TransactionPricing;
import com.socotra.platform.tools.ULID;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class InvoiceFilterUtils {

    public static List<Map<String, String>> policyInvoiceCharges(
            Map<ULID, Map<String, String>> pricingCharges,
            Map<ULID, Map<String, BigDecimal>> pricingChargesNum,
            Object quote,
            String channel) {

        BigDecimal totalItem = BigDecimal.ZERO;
        BigDecimal totalInvoice = BigDecimal.ZERO;
        BigDecimal brokerageTotal = BigDecimal.ZERO;
        NumberFormat usFormatter = NumberFormat.getCurrencyInstance(Locale.US);
        usFormatter.setMaximumFractionDigits(2);

        List<Map<String, String>> vehicleRows = new ArrayList<>();
        List<Map<String, String>> trailerRows = new ArrayList<>();
        List<Map<String, String>> locationRows = new ArrayList<>();
        Map<String, String> roadsideRow = null;
        Map<String, String> totalsRow = null;
        Map<String, String> brokerRow = null;

        ExposureData exposures = extractExposures(quote);

        for (Map.Entry<ULID, Map<String, String>> entry : pricingCharges.entrySet()) {
            ULID locator = entry.getKey();
            Map<String, String> formattedMap = entry.getValue();
            Map<String, BigDecimal> numericMap = pricingChargesNum.get(locator);

            Map<String, String> output = new HashMap<>();
            output.put("locator", locator.toString());

            boolean isRoadside = exposures.roadsideAssistance != null &&
                    exposures.roadsideAssistance.locator().equals(locator);
            boolean isTotalRow = formattedMap.containsKey("invoicePremiumTotal");

            if (isRoadside) {
                output.put("exposureDescription", "Roadside Assistance");
            } else if (!isTotalRow) {
                setExposureDescription(output, locator, exposures);
            }

            for (Map.Entry<String, String> formattedEntry : formattedMap.entrySet()) {
                String key = formattedEntry.getKey();
                String formattedValue = formattedEntry.getValue();
                BigDecimal numeric = numericMap.getOrDefault(key, BigDecimal.ZERO);

                output.put(key, formattedValue);

                BigDecimal premium = parseCurrency(output.get("invoicePremium"));
                BigDecimal gst = parseCurrency(output.get("invoiceGST"));
                BigDecimal fENZLevy = parseCurrency(output.get("fENZLevy"));
                BigDecimal totalCharges = premium.add(gst).add(fENZLevy);
                output.put("sumOfChargeExposure", usFormatter.format(totalCharges));

                if (!isTotalRow) {
                    if (key.matches("invoicePremium|fENZLevy|invoiceGST")) {
                        totalItem = totalItem.add(numeric);
                    }
                } else {
                    if (key.startsWith("brokerage")) {
                        brokerRow = ensureBrokerRow(brokerRow);
                        brokerRow.put(key, formattedValue);
                        brokerageTotal = brokerageTotal.add(numeric);
                    } else {
                        totalsRow = ensureTotalsRow(totalsRow, locator);
                        totalsRow.put(key, formattedValue);
                        if (key.matches("invoicePremiumTotal|invoiceGSTTotal|fENZLevyTotal")) {
                            totalInvoice = totalInvoice.add(numeric);
                        }
                    }
                }
            }

            if (!isTotalRow) {
                output.put("invoiceTotal", usFormatter.format(totalItem));

                if (isRoadside) {
                    roadsideRow = output;
                } else {
                    categorizeExposureRow(output, locator, exposures, vehicleRows, trailerRows, locationRows);
                }
            }
        }

        finalizeTotals(totalsRow, brokerRow, usFormatter, totalInvoice, brokerageTotal);

        return assembleLineItems(vehicleRows, trailerRows, locationRows, roadsideRow,
                totalsRow, brokerRow, channel, usFormatter);
    }

    private static ExposureData extractExposures(Object quote) {
        ExposureData data = new ExposureData();

        if (quote instanceof ClassicCoverQuote q) {
            data.roadsideAssistance = q.roadsideAssistanceExposure();
            data.trailerExposuresQuote = q.trailerExposures();
            data.locationExposuresQuote = q.partsAccessoriesLocationExposures();
            data.vehicleExposures = q.classicVehicleExposures();
        } else if (quote instanceof PrestigeCoverQuote q) {
            data.roadsideAssistance = q.roadsideAssistanceExposure();
            data.trailerExposuresQuote = q.trailerExposures();
            data.locationExposuresQuote = q.partsAccessoriesLocationExposures();
            data.vehicleExposures = q.prestigeVehicleExposures();
        } else if (quote instanceof MotorcycleCoverQuote q) {
            data.roadsideAssistance = q.roadsideAssistanceExposure();
            data.trailerExposuresQuote = q.trailerExposures();
            data.locationExposuresQuote = q.partsAccessoriesLocationExposures();
            data.vehicleExposures = q.motorcycleVehicleExposures();
        } else if (quote instanceof ClassicCoverSegment s) {
            data.roadsideAssistance = s.roadsideAssistanceExposure();
            data.trailerExposuresPolicy = s.trailerExposures();
            data.locationExposuresPolicy = s.partsAccessoriesLocationExposures();
            data.vehicleExposures = s.classicVehicleExposures();
        } else if (quote instanceof PrestigeCoverSegment s) {
            data.roadsideAssistance = s.roadsideAssistanceExposure();
            data.trailerExposuresPolicy = s.trailerExposures();
            data.locationExposuresPolicy = s.partsAccessoriesLocationExposures();
            data.vehicleExposures = s.prestigeVehicleExposures();
        } else if (quote instanceof MotorcycleCoverSegment s) {
            data.roadsideAssistance = s.roadsideAssistanceExposure();
            data.trailerExposuresPolicy = s.trailerExposures();
            data.locationExposuresPolicy = s.partsAccessoriesLocationExposures();
            data.vehicleExposures = s.motorcycleVehicleExposures();
        }

        return data;
    }

    private static void setExposureDescription(Map<String, String> output, ULID locator, ExposureData exposures) {
        if (exposures.vehicleExposures != null) {
            for (Object exposure : exposures.vehicleExposures) {
                String vehicleName = getVehicleName(exposure, locator);
                if (vehicleName != null) {
                    output.put("exposureDescription", vehicleName);
                    return;
                }
            }
        }

        String locationDesc = getLocationDescription(locator, exposures);
        if (locationDesc != null) {
            output.put("exposureDescription", locationDesc);
            return;
        }

        String trailerDesc = getTrailerDescription(locator, exposures);
        if (trailerDesc != null) {
            output.put("exposureDescription", trailerDesc);
        }
    }

    private static String getVehicleName(Object exposure, ULID locator) {
        if (exposure instanceof ClassicVehicleExposureQuote e && e.locator().equals(locator)) {
            return getVehicleNameClassic(e);
        } else if (exposure instanceof PrestigeVehicleExposureQuote e && e.locator().equals(locator)) {
            return getVehicleNamePrestige(e);
        } else if (exposure instanceof MotorcycleVehicleExposureQuote e && e.locator().equals(locator)) {
            return getVehicleNameMotorcycle(e);
        } else if (exposure instanceof ClassicVehicleExposurePolicy e && e.locator().equals(locator)) {
            return getVehicleNameClassic(e);
        } else if (exposure instanceof PrestigeVehicleExposurePolicy e && e.locator().equals(locator)) {
            return getVehicleNamePrestige(e);
        } else if (exposure instanceof MotorcycleVehicleExposurePolicy e && e.locator().equals(locator)) {
            return getVehicleNameMotorcycle(e);
        }
        return null;
    }

    private static String getLocationDescription(ULID locator, ExposureData exposures) {
        if (exposures.locationExposuresQuote != null) {
            for (PartsAccessoriesLocationExposureQuote loc : exposures.locationExposuresQuote) {
                if (loc.locator().equals(locator)) {
                    return formatLocationDescription(loc.data().address());
                }
            }
        }
        if (exposures.locationExposuresPolicy != null) {
            for (PartsAccessoriesLocationExposurePolicy loc : exposures.locationExposuresPolicy) {
                if (loc.locator().equals(locator)) {
                    return formatLocationDescription(loc.data().address());
                }
            }
        }
        return null;
    }

    private static String formatLocationDescription(Address address) {
        StringBuilder desc = new StringBuilder("Parts & Accessories");
        return desc.toString();
    }

    private static String getTrailerDescription(ULID locator, ExposureData exposures) {
        if (exposures.trailerExposuresQuote != null) {
            for (TrailerExposureQuote trailer : exposures.trailerExposuresQuote) {
                if (trailer.locator().equals(locator)) {
                    return formatTrailerName(trailer);
                }
            }
        }
        if (exposures.trailerExposuresPolicy != null) {
            for (TrailerExposurePolicy trailer  : exposures.trailerExposuresPolicy) {
                if (trailer.locator().equals(locator)) {
                    return formatTrailerName(trailer);
                }
            }
        }
        return null;
    }

    private static String formatTrailerName(TrailerExposureQuote trailerData) {
        if (trailerData.data().vehicleSubModel() == null || trailerData.data().vehicleSubModel().isBlank()) {
            return String.format("%s %s %s | %s",
                    trailerData.data().vehicleYear(),
                    trailerData.data().vehicleMake(),
                    trailerData.data().vehicleModel(),
                    trailerData.data().vehicleRegistrationNumber());
        }
        return String.format("%s %s %s %s | %s",
                trailerData.data().vehicleYear(),
                trailerData.data().vehicleMake(),
                trailerData.data().vehicleModel(),
                trailerData.data().vehicleSubModel(),
                trailerData.data().vehicleRegistrationNumber());
    }

    private static String formatTrailerName(TrailerExposurePolicy trailerData) {
        if (trailerData.data().vehicleSubModel() == null || trailerData.data().vehicleSubModel().isBlank()) {
            return String.format("%s %s %s | %s",
                    trailerData.data().vehicleYear(),
                    trailerData.data().vehicleMake(),
                    trailerData.data().vehicleModel(),
                    trailerData.data().vehicleRegistrationNumber());
        }
        return String.format("%s %s %s %s | %s",
                trailerData.data().vehicleYear(),
                trailerData.data().vehicleMake(),
                trailerData.data().vehicleModel(),
                trailerData.data().vehicleSubModel(),
                trailerData.data().vehicleRegistrationNumber());
    }

    private static void categorizeExposureRow(Map<String, String> output, ULID locator, ExposureData exposures, List<Map<String, String>> vehicleRows, List<Map<String, String>> trailerRows, List<Map<String, String>> locationRows) {
        if (isVehicleExposure(locator, exposures)) {
            vehicleRows.add(output);
        } else if (isTrailerExposure(locator, exposures)) {
            trailerRows.add(output);
        } else if (isLocationExposure(locator, exposures)) {
            locationRows.add(output);
        }
    }

    private static boolean isVehicleExposure(ULID locator, ExposureData exposures) {
        if (exposures.vehicleExposures == null) return false;
        for (Object exp : exposures.vehicleExposures) {
            if (matchesLocator(exp, locator)) return true;
        }
        return false;
    }

    private static boolean isTrailerExposure(ULID locator, ExposureData exposures) {
        if (exposures.trailerExposuresQuote != null) {
            for (TrailerExposureQuote t : exposures.trailerExposuresQuote) {
                if (t.locator().equals(locator)) return true;
            }
        }
        if (exposures.trailerExposuresPolicy != null) {
            for (TrailerExposurePolicy t : exposures.trailerExposuresPolicy) {
                if (t.locator().equals(locator)) return true;
            }
        }
        return false;
    }

    private static boolean isLocationExposure(ULID locator, ExposureData exposures) {
        if (exposures.locationExposuresQuote != null) {
            for (PartsAccessoriesLocationExposureQuote l : exposures.locationExposuresQuote) {
                if (l.locator().equals(locator)) return true;
            }
        }
        if (exposures.locationExposuresPolicy != null) {
            for (PartsAccessoriesLocationExposurePolicy l : exposures.locationExposuresPolicy) {
                if (l.locator().equals(locator)) return true;
            }
        }
        return false;
    }

    private static boolean matchesLocator(Object exposure, ULID locator) {
        return (exposure instanceof ClassicVehicleExposureQuote exp1 && exp1.locator().equals(locator)) ||
                (exposure instanceof PrestigeVehicleExposureQuote exp2 && exp2.locator().equals(locator)) ||
                (exposure instanceof MotorcycleVehicleExposureQuote exp3 && exp3.locator().equals(locator)) ||
                (exposure instanceof ClassicVehicleExposurePolicy exp4 && exp4.locator().equals(locator)) ||
                (exposure instanceof PrestigeVehicleExposurePolicy exp5 && exp5.locator().equals(locator)) ||
                (exposure instanceof MotorcycleVehicleExposurePolicy exp6 && exp6.locator().equals(locator));
    }

    private static Map<String, String> ensureBrokerRow(Map<String, String> brokerRow) {
        if (brokerRow == null) {
            brokerRow = new HashMap<>();
            brokerRow.put("locator", "broker-fees");
            brokerRow.put("exposureDescription", "BROKERAGE");
        }
        return brokerRow;
    }

    private static Map<String, String> ensureTotalsRow(Map<String, String> totalsRow, ULID locator) {
        if (totalsRow == null) {
            totalsRow = new HashMap<>();
            totalsRow.put("locator", locator.toString());
            totalsRow.put("exposureDescription", "TOTAL DUE");
        }
        return totalsRow;
    }

    private static void finalizeTotals(Map<String, String> totalsRow, Map<String, String> brokerRow,
                                       NumberFormat formatter, BigDecimal totalInvoice, BigDecimal brokerageTotal) {
        if (totalsRow != null) {
            totalsRow.put("invoiceTotal", formatter.format(totalInvoice));
            BigDecimal premiumTotal = parseCurrency(totalsRow.get("invoicePremiumTotal"));
            BigDecimal gstTotal = parseCurrency(totalsRow.get("invoiceGSTTotal"));
            BigDecimal fENZLevyTotal = parseCurrency(totalsRow.get("fENZLevyTotal"));
            BigDecimal totalCharges = premiumTotal.add(gstTotal).add(fENZLevyTotal);
            totalsRow.put("sumOfCharges", formatter.format(totalCharges));
        }

        if (brokerRow != null) {
            brokerRow.put("invoiceTotal", formatter.format(brokerageTotal));
        }
    }

    public static List<Map<String, String>> assembleLineItems(
            List<Map<String, String>> vehicleRows,
            List<Map<String, String>> trailerRows,
            List<Map<String, String>> locationRows,
            Map<String, String> roadsideRow,
            Map<String, String> totalsRow,
            Map<String, String> brokerRow,
            String channel,
            NumberFormat formatter) {

        List<Map<String, String>> lineItems = new ArrayList<>();
        lineItems.addAll(vehicleRows);
        lineItems.addAll(trailerRows);
        lineItems.addAll(locationRows);

        if (roadsideRow != null) lineItems.add(roadsideRow);
        if (totalsRow != null) lineItems.add(totalsRow);
        if (brokerRow != null && "Broker".equals(channel)) lineItems.add(brokerRow);

        if (totalsRow != null && brokerRow != null && "Broker".equals(channel)) {
            BigDecimal chargesTotal = parseCurrency(totalsRow.get("invoiceTotal"));
            BigDecimal brokerTotal = parseCurrency(brokerRow.get("invoiceTotal"));
            BigDecimal totalDue = chargesTotal.subtract(brokerTotal);

            Map<String, String> dueRow = new HashMap<>();
            dueRow.put("locator", "total-due");
            dueRow.put("exposureDescription", "TOTAL DUE");
            dueRow.put("invoiceTotalDue", formatter.format(totalDue.abs()));
            lineItems.add(dueRow);
        }

        return lineItems;
    }

    public static BigDecimal parseCurrency(String value) {
        if (value == null || value.isBlank()) return BigDecimal.ZERO;
        return new BigDecimal(value.replaceAll("[$,]", ""));
    }

    public static String formatVehicleName(VehicleDetails details) {
        List<String> parts = new ArrayList<>();

        if (details.vehicleYear() != null) {
            parts.add(String.valueOf(details.vehicleYear()));
        }
        if (details.vehicleMake() != null && !details.vehicleMake().isBlank()) {
            parts.add(details.vehicleMake());
        }
        if (details.vehicleModel() != null && !details.vehicleModel().isBlank()) {
            parts.add(details.vehicleModel());
        }
        if (details.vehicleSubModel() != null && !details.vehicleSubModel().isBlank()) {
            parts.add(details.vehicleSubModel());
        }

        String vehicleName = String.join(" ", parts);

        if (details.vehicleRegistrationNumber() != null && !details.vehicleRegistrationNumber().isBlank()) {
            return vehicleName + " | " + details.vehicleRegistrationNumber();
        }

        return vehicleName;
    }

    private static String getVehicleNameClassic(ClassicVehicleExposureQuote exposure) {
        return formatVehicleName(exposure.data().vehicleDetails());
    }

    private static String getVehicleNamePrestige(PrestigeVehicleExposureQuote exposure) {
        return formatVehicleName(exposure.data().vehicleDetails());
    }

    private static String getVehicleNameMotorcycle(MotorcycleVehicleExposureQuote exposure) {
        return formatVehicleName(exposure.data().vehicleDetails());
    }

    private static String getVehicleNameClassic(ClassicVehicleExposurePolicy exposure) {
        return formatVehicleName(exposure.data().vehicleDetails());
    }

    private static String getVehicleNamePrestige(PrestigeVehicleExposurePolicy exposure) {
        return formatVehicleName(exposure.data().vehicleDetails());
    }

    private static String getVehicleNameMotorcycle(MotorcycleVehicleExposurePolicy exposure) {
        return formatVehicleName(exposure.data().vehicleDetails());
    }

    public static class ExposureData {
        RoadsideAssistanceExposure roadsideAssistance;
        Collection<TrailerExposureQuote> trailerExposuresQuote;
        Collection<PartsAccessoriesLocationExposureQuote> locationExposuresQuote;
        Collection<TrailerExposurePolicy> trailerExposuresPolicy;
        Collection<PartsAccessoriesLocationExposurePolicy> locationExposuresPolicy;
        Collection<?> vehicleExposures;
    }
}
