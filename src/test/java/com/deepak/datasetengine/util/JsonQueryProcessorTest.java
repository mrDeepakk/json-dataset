package com.deepak.datasetengine.util;

import com.deepak.datasetengine.exception.CustomException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for {@link JsonQueryProcessor}.
 * No Spring context needed — pure Java unit tests.
 */
class JsonQueryProcessorTest {

    private JsonQueryProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new JsonQueryProcessor();
    }

    // ── Sample data ───────────────────────────────────────────────────────

    private List<Map<String, Object>> sampleRecords() {
        List<Map<String, Object>> records = new ArrayList<>();
        records.add(Map.of("id", 1, "name", "John", "age", 30, "department", "Engineering"));
        records.add(Map.of("id", 2, "name", "Alice", "age", 28, "department", "Marketing"));
        records.add(Map.of("id", 3, "name", "Jane", "age", 25, "department", "Engineering"));
        records.add(Map.of("id", 4, "name", "Bob", "age", 35, "department", "HR"));
        return records;
    }

    // ── groupBy ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("groupBy: should create correct groups for 'department' field")
    void groupBy_validField_returnsGroupedMap() {
        List<Map<String, Object>> records = sampleRecords();

        var result = processor.groupBy(records, "department");

        assertThat(result).containsKeys("Engineering", "Marketing", "HR");
        assertThat(result.get("Engineering")).hasSize(2);
        assertThat(result.get("Marketing")).hasSize(1);
        assertThat(result.get("HR")).hasSize(1);
    }

    @Test
    @DisplayName("groupBy: should throw CustomException for unknown field")
    void groupBy_invalidField_throwsCustomException() {
        List<Map<String, Object>> records = sampleRecords();

        assertThatThrownBy(() -> processor.groupBy(records, "nonExistentField"))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("nonExistentField");
    }

    @Test
    @DisplayName("groupBy: single record should produce a single group")
    void groupBy_singleRecord_singleGroup() {
        List<Map<String, Object>> records = List.of(
                Map.of("name", "Solo", "dept", "IT"));

        var result = processor.groupBy(records, "dept");

        assertThat(result).hasSize(1);
        assertThat(result).containsKey("IT");
    }

    // ── sortBy ascending ──────────────────────────────────────────────────

    @Test
    @DisplayName("sortBy: should sort numerics ascending by 'age'")
    void sortBy_numericField_ascending() {
        List<Map<String, Object>> records = sampleRecords();

        List<Map<String, Object>> result = processor.sortBy(records, "age", true);

        assertThat(result).hasSize(4);
        assertThat(result.get(0).get("age")).isEqualTo(25);
        assertThat(result.get(1).get("age")).isEqualTo(28);
        assertThat(result.get(2).get("age")).isEqualTo(30);
        assertThat(result.get(3).get("age")).isEqualTo(35);
    }

    @Test
    @DisplayName("sortBy: should sort numerics descending by 'age'")
    void sortBy_numericField_descending() {
        List<Map<String, Object>> records = sampleRecords();

        List<Map<String, Object>> result = processor.sortBy(records, "age", false);

        assertThat(result.get(0).get("age")).isEqualTo(35);
        assertThat(result.get(3).get("age")).isEqualTo(25);
    }

    @Test
    @DisplayName("sortBy: should sort strings alphabetically ascending by 'name'")
    void sortBy_stringField_ascending() {
        List<Map<String, Object>> records = sampleRecords();

        List<Map<String, Object>> result = processor.sortBy(records, "name", true);

        List<String> names = result.stream()
                .map(r -> (String) r.get("name"))
                .toList();

        assertThat(names).containsExactly("Alice", "Bob", "Jane", "John");
    }

    @Test
    @DisplayName("sortBy: should not mutate the original list")
    void sortBy_doesNotMutateOriginalList() {
        List<Map<String, Object>> original = new ArrayList<>(sampleRecords());
        List<Map<String, Object>> originalCopy = new ArrayList<>(original);

        processor.sortBy(original, "age", true);

        assertThat(original).isEqualTo(originalCopy);
    }

    @Test
    @DisplayName("sortBy: should throw CustomException for unknown field")
    void sortBy_invalidField_throwsCustomException() {
        List<Map<String, Object>> records = sampleRecords();

        assertThatThrownBy(() -> processor.sortBy(records, "salary", true))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("salary");
    }
}
