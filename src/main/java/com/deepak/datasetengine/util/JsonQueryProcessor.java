package com.deepak.datasetengine.util;

import com.deepak.datasetengine.exception.CustomException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Stateless utility component that performs dynamic in-memory grouping and
 * sorting over a list of JSON records ({@code Map<String, Object>}).
 *
 * <p>
 * Both operations are O(n log n) or better and do not require any
 * database-side processing, which keeps the implementation database-agnostic.
 */
@Slf4j
@Component
public class JsonQueryProcessor {

    /**
     * Groups {@code records} by the value of {@code groupByField}.
     *
     * @param records      flat list of JSON records
     * @param groupByField field key to group on
     * @return map from group-key string to the list of records in that group,
     *         ordered by insertion order of the first encountered key
     * @throws CustomException if {@code groupByField} is absent from every record
     */
    public Map<String, List<Map<String, Object>>> groupBy(
            List<Map<String, Object>> records,
            String groupByField) {

        log.debug("groupBy(field='{}', recordCount={})", groupByField, records.size());
        validateFieldExists(records, groupByField);

        // LinkedHashMap preserves insertion order of discovered groups
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        for (Map<String, Object> record : records) {
            String groupKey = extractFieldAsString(record, groupByField);
            grouped.computeIfAbsent(groupKey, k -> new ArrayList<>()).add(record);
        }

        log.debug("groupBy produced {} groups for field '{}'", grouped.size(), groupByField);
        return grouped;
    }

    /**
     * Sorts {@code records} by the value of {@code sortByField}.
     *
     * <p>
     * Numbers ({@link Number}) are compared numerically; everything else is
     * compared lexicographically by its {@code toString()} value.
     *
     * @param records     flat list of JSON records
     * @param sortByField field key to sort on
     * @param ascending   {@code true} for ascending, {@code false} for descending
     * @return new sorted list (original list is not mutated)
     * @throws CustomException if {@code sortByField} is absent from every record
     */
    public List<Map<String, Object>> sortBy(
            List<Map<String, Object>> records,
            String sortByField,
            boolean ascending) {

        log.debug("sortBy(field='{}', ascending={}, recordCount={})", sortByField, ascending, records.size());
        validateFieldExists(records, sortByField);

        Comparator<Map<String, Object>> comparator = (r1, r2) -> {
            Object v1 = r1.get(sortByField);
            Object v2 = r2.get(sortByField);
            return compareValues(v1, v2);
        };

        if (!ascending) {
            comparator = comparator.reversed();
        }

        List<Map<String, Object>> sorted = records.stream()
                .sorted(comparator)
                .collect(Collectors.toList());

        log.debug("sortBy completed for field '{}'", sortByField);
        return sorted;
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /**
     * Ensures at least one record in the list contains the given field.
     *
     * @throws CustomException (400) if the field is not found in any record
     */
    private void validateFieldExists(List<Map<String, Object>> records, String field) {
        boolean anyMatch = records.stream().anyMatch(r -> r.containsKey(field));
        if (!anyMatch) {
            throw new CustomException(
                    HttpStatus.BAD_REQUEST,
                    "Field '" + field + "' not found in any record of the dataset");
        }
    }

    /**
     * Extracts the value of {@code field} from {@code record} as a string.
     * Records that do not contain the field default to the string {@code "null"}.
     */
    private String extractFieldAsString(Map<String, Object> record, String field) {
        Object value = record.get(field);
        return value == null ? "null" : value.toString();
    }

    /**
     * Compares two field values. Numbers are compared numerically (as doubles),
     * all other types are compared as strings.
     */
    @SuppressWarnings("unchecked")
    private int compareValues(Object v1, Object v2) {
        if (v1 == null && v2 == null)
            return 0;
        if (v1 == null)
            return -1;
        if (v2 == null)
            return 1;

        if (v1 instanceof Number n1 && v2 instanceof Number n2) {
            return Double.compare(n1.doubleValue(), n2.doubleValue());
        }

        return v1.toString().compareToIgnoreCase(v2.toString());
    }
}
