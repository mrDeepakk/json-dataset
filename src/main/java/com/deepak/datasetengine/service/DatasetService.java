package com.deepak.datasetengine.service;

import com.deepak.datasetengine.dto.InsertRecordRequestDTO;
import com.deepak.datasetengine.dto.QueryResponseDTO;

/**
 * Contract for dataset operations: inserting records and querying them
 * with dynamic groupBy / sortBy parameters.
 */
public interface DatasetService {

    /**
     * Persists a JSON record under the given dataset name.
     *
     * @param datasetName logical name of the dataset
     * @param request     DTO containing the arbitrary JSON fields
     * @return response DTO with message, dataset name, and generated record ID
     */
    QueryResponseDTO insertRecord(String datasetName, InsertRecordRequestDTO request);

    /**
     * Retrieves records for the dataset and groups them by the specified field.
     *
     * @param datasetName logical name of the dataset
     * @param groupBy     field name to group on
     * @return response DTO with {@code groupedRecords} map
     */
    QueryResponseDTO queryGroupBy(String datasetName, String groupBy);

    /**
     * Retrieves records for the dataset and sorts them by the specified field.
     *
     * @param datasetName logical name of the dataset
     * @param sortBy      field name to sort on
     * @param order       sort direction – {@code "asc"} or {@code "desc"}
     * @return response DTO with {@code sortedRecords} list
     */
    QueryResponseDTO querySortBy(String datasetName, String sortBy, String order);
}
