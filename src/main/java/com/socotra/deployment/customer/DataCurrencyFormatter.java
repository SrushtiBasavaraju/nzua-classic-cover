package com.socotra.deployment.customer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;

public class DataCurrencyFormatter {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new Jdk8Module())
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

    @SuppressWarnings("unchecked")
    private static boolean formatCurrencyAt(Map<String, Object> root, int count, String... path) {
        // Use a US currency formatter inside the helper
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        formatter.setMaximumFractionDigits(count);
        formatter.setMinimumFractionDigits(count);

        Map<String, Object> current = root;
        for (int i = 0; i < path.length - 1; i++) {
            Object next = current.get(path[i]);
            if (!(next instanceof Map)) return false;
            current = (Map<String, Object>) next;
        }

        String lastKey = path[path.length - 1];
        Object value = current.get(lastKey);
        if (value == null) return false;

        try {
            Number num;
            if (value instanceof Number) {
                num = (Number) value;
            } else {
                num = new BigDecimal(value.toString());
            }
            current.put(lastKey, formatter.format(num));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Converts a list of Objects into list of maps,
     * and formats specified fields as US currency.
     *
     * @param items list of Objects
     * @param fields array of dot-separated field paths to format
     * @return list of formatted maps
     */
    public static <T> List<Map<String, Object>> formatObjects(
            Collection<T> items, String[] fields, int count) {

        List<Map<String, Object>> result = new ArrayList<>();

        for (T item : items) {
            Map<String, Object> copy = MAPPER.convertValue(item, new TypeReference<Map<String, Object>>() {});
            for (String fieldPath : fields) {
                String[] path = fieldPath.split("\\.");
                formatCurrencyAt(copy, count, path);
            }
            result.add(copy);
        }

        return result;
    }

    // Overload without `count` → defaults to 2
    public static <T> List<Map<String, Object>> formatObjects(
            Collection<T> items, String[] fields) {
        return formatObjects(items, fields, 2);
    }
}
