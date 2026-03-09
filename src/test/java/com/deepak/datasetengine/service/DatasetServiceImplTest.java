package com.deepak.datasetengine.service;

import com.deepak.datasetengine.dto.InsertRecordRequestDTO;
import com.deepak.datasetengine.dto.QueryResponseDTO;
import com.deepak.datasetengine.entity.DatasetRecord;
import com.deepak.datasetengine.exception.CustomException;
import com.deepak.datasetengine.repository.DatasetRecordRepository;
import com.deepak.datasetengine.util.JsonQueryProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link DatasetServiceImpl}.
 * The repository and JsonQueryProcessor are mocked so tests run in-process.
 */
@ExtendWith(MockitoExtension.class)
class DatasetServiceImplTest {

    @Mock
    private DatasetRecordRepository repository;

    @Mock
    private JsonQueryProcessor queryProcessor;

    @InjectMocks
    private DatasetServiceImpl service;

    private static final String DATASET = "test_dataset";

    // ── Helpers ───────────────────────────────────────────────────────────

    private InsertRecordRequestDTO buildRequest(Map<String, Object> fields) {
        InsertRecordRequestDTO dto = new InsertRecordRequestDTO();
        fields.forEach(dto::addField);
        return dto;
    }

    private DatasetRecord buildSavedRecord(Long id, Map<String, Object> json) {
        return DatasetRecord.builder()
                .id(id)
                .datasetName(DATASET)
                .jsonData(json)
                .build();
    }

    // ── insertRecord ──────────────────────────────────────────────────────

    @Test
    @DisplayName("insertRecord: should persist record and return correct response")
    void insertRecord_success() {
        Map<String, Object> payload = Map.of("id", 1, "name", "John", "age", 30);
        InsertRecordRequestDTO request = buildRequest(payload);

        DatasetRecord saved = buildSavedRecord(1L, payload);
        when(repository.save(any(DatasetRecord.class))).thenReturn(saved);

        QueryResponseDTO response = service.insertRecord(DATASET, request);

        assertThat(response.getMessage()).isEqualTo("Record added successfully");
        assertThat(response.getDataset()).isEqualTo(DATASET);
        assertThat(response.getRecordId()).isEqualTo(1L);
        verify(repository, times(1)).save(any(DatasetRecord.class));
    }

    @Test
    @DisplayName("insertRecord: should throw CustomException for empty payload")
    void insertRecord_emptyPayload_throwsException() {
        InsertRecordRequestDTO request = new InsertRecordRequestDTO();

        assertThatThrownBy(() -> service.insertRecord(DATASET, request))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("must not be empty");

        verify(repository, never()).save(any());
    }

    // ── queryGroupBy ──────────────────────────────────────────────────────

    @Test
    @DisplayName("queryGroupBy: should return grouped records from processor")
    void queryGroupBy_success() {
        Map<String, Object> r1 = Map.of("name", "John", "dept", "Eng");
        Map<String, Object> r2 = Map.of("name", "Alice", "dept", "Marketing");
        DatasetRecord dr1 = buildSavedRecord(1L, r1);
        DatasetRecord dr2 = buildSavedRecord(2L, r2);

        when(repository.findByDatasetNameOrderByIdAsc(DATASET)).thenReturn(List.of(dr1, dr2));
        when(queryProcessor.groupBy(any(), eq("dept")))
                .thenReturn(Map.of("Eng", List.of(r1), "Marketing", List.of(r2)));

        QueryResponseDTO response = service.queryGroupBy(DATASET, "dept");

        assertThat(response.getGroupedRecords()).containsKeys("Eng", "Marketing");
        assertThat(response.getSortedRecords()).isNull();
    }

    @Test
    @DisplayName("queryGroupBy: should throw 404 when dataset has no records")
    void queryGroupBy_emptyDataset_throwsNotFoundException() {
        when(repository.findByDatasetNameOrderByIdAsc(DATASET))
                .thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> service.queryGroupBy(DATASET, "dept"))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("not found");
    }

    // ── querySortBy ───────────────────────────────────────────────────────

    @Test
    @DisplayName("querySortBy: should return ascending sorted records")
    void querySortBy_ascending_success() {
        Map<String, Object> r1 = Map.of("name", "Jane", "age", 25);
        Map<String, Object> r2 = Map.of("name", "John", "age", 30);
        DatasetRecord dr1 = buildSavedRecord(1L, r1);
        DatasetRecord dr2 = buildSavedRecord(2L, r2);

        when(repository.findByDatasetNameOrderByIdAsc(DATASET)).thenReturn(List.of(dr2, dr1));
        when(queryProcessor.sortBy(any(), eq("age"), eq(true)))
                .thenReturn(List.of(r1, r2));

        QueryResponseDTO response = service.querySortBy(DATASET, "age", "asc");

        assertThat(response.getSortedRecords()).hasSize(2);
        assertThat(response.getSortedRecords().get(0).get("age")).isEqualTo(25);
        assertThat(response.getGroupedRecords()).isNull();
    }

    @Test
    @DisplayName("querySortBy: should pass ascending=false for 'desc' order")
    void querySortBy_descending_passesCorrectFlag() {
        Map<String, Object> r1 = Map.of("age", 30);
        DatasetRecord dr = buildSavedRecord(1L, r1);

        when(repository.findByDatasetNameOrderByIdAsc(DATASET)).thenReturn(List.of(dr));
        when(queryProcessor.sortBy(any(), anyString(), eq(false))).thenReturn(List.of(r1));

        service.querySortBy(DATASET, "age", "desc");

        verify(queryProcessor).sortBy(any(), eq("age"), eq(false));
    }

    @Test
    @DisplayName("querySortBy: should throw 404 when dataset has no records")
    void querySortBy_emptyDataset_throwsNotFoundException() {
        when(repository.findByDatasetNameOrderByIdAsc(DATASET))
                .thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> service.querySortBy(DATASET, "age", "asc"))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("not found");
    }
}
