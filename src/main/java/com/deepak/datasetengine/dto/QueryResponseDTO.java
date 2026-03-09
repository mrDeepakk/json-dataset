package com.deepak.datasetengine.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * Unified response DTO for both insert and query operations.
 * Fields are omitted from the JSON output when {@code null},
 * giving a clean response per operation type.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Generic response envelope for dataset operations")
public class QueryResponseDTO {

    // ── Insert response fields ──────────────────────────────────────────
    @Schema(description = "Human-readable status message", example = "Record added successfully")
    private String message;

    @Schema(description = "Name of the target dataset", example = "employee_dataset")
    private String dataset;

    @Schema(description = "Auto-generated database ID of the inserted record", example = "1")
    private Long recordId;

    // ── GroupBy response field ──────────────────────────────────────────
    @Schema(description = "Records grouped by the requested field key")
    private Map<String, List<Map<String, Object>>> groupedRecords;

    // ── SortBy response field ───────────────────────────────────────────
    @Schema(description = "Records sorted by the requested field")
    private List<Map<String, Object>> sortedRecords;
}
