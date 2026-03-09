package com.deepak.datasetengine.service;

import com.deepak.datasetengine.dto.InsertRecordRequestDTO;
import com.deepak.datasetengine.dto.QueryResponseDTO;
import com.deepak.datasetengine.entity.DatasetRecord;
import com.deepak.datasetengine.exception.CustomException;
import com.deepak.datasetengine.repository.DatasetRecordRepository;
import com.deepak.datasetengine.util.JsonQueryProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Primary implementation of {@link DatasetService}.
 * <p>
 * Orchestrates persistence via {@link DatasetRecordRepository} and
 * in-memory query processing via {@link JsonQueryProcessor}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DatasetServiceImpl implements DatasetService {

    private final DatasetRecordRepository repository;
    private final JsonQueryProcessor queryProcessor;

    // ── Insert ────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public QueryResponseDTO insertRecord(String datasetName, InsertRecordRequestDTO request) {
        log.info("Inserting record into dataset '{}'", datasetName);

        if (request.getFields() == null || request.getFields().isEmpty()) {
            throw new CustomException(HttpStatus.BAD_REQUEST,
                    "Record payload must not be empty");
        }

        DatasetRecord record = DatasetRecord.builder()
                .datasetName(datasetName)
                .jsonData(request.getFields())
                .build();

        DatasetRecord saved = repository.save(record);
        log.info("Record saved with id={} in dataset='{}'", saved.getId(), datasetName);

        return QueryResponseDTO.builder()
                .message("Record added successfully")
                .dataset(datasetName)
                .recordId(saved.getId())
                .build();
    }

    // ── GroupBy ───────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public QueryResponseDTO queryGroupBy(String datasetName, String groupBy) {
        log.info("GroupBy query on dataset='{}' field='{}'", datasetName, groupBy);

        List<Map<String, Object>> records = fetchRecords(datasetName);

        Map<String, List<Map<String, Object>>> groupedRecords = queryProcessor.groupBy(records, groupBy);

        return QueryResponseDTO.builder()
                .groupedRecords(groupedRecords)
                .build();
    }

    // ── SortBy ────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public QueryResponseDTO querySortBy(String datasetName, String sortBy, String order) {
        log.info("SortBy query on dataset='{}' field='{}' order='{}'", datasetName, sortBy, order);

        boolean ascending = !"desc".equalsIgnoreCase(order);
        List<Map<String, Object>> records = fetchRecords(datasetName);

        List<Map<String, Object>> sortedRecords = queryProcessor.sortBy(records, sortBy, ascending);

        return QueryResponseDTO.builder()
                .sortedRecords(sortedRecords)
                .build();
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    /**
     * Loads all records for a dataset and validates that the dataset is non-empty.
     *
     * @throws CustomException (404) if the dataset has no records
     */
    private List<Map<String, Object>> fetchRecords(String datasetName) {
        List<DatasetRecord> entities = repository.findByDatasetNameOrderByIdAsc(datasetName);

        if (entities.isEmpty()) {
            throw new CustomException(HttpStatus.NOT_FOUND,
                    "Dataset '" + datasetName + "' not found or contains no records");
        }

        return entities.stream()
                .map(DatasetRecord::getJsonData)
                .toList();
    }
}
