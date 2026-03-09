package com.deepak.datasetengine.controller;

import com.deepak.datasetengine.dto.InsertRecordRequestDTO;
import com.deepak.datasetengine.dto.QueryResponseDTO;
import com.deepak.datasetengine.exception.CustomException;
import com.deepak.datasetengine.service.DatasetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing three dataset operations:
 * <ol>
 * <li>POST /api/dataset/{datasetName}/record — Insert a JSON record</li>
 * <li>GET /api/dataset/{datasetName}/query?groupBy=… — Group records</li>
 * <li>GET /api/dataset/{datasetName}/query?sortBy=…&order=… — Sort records</li>
 * </ol>
 */
@Slf4j
@RestController
@RequestMapping("/api/dataset")
@RequiredArgsConstructor
@Tag(name = "Dataset Engine", description = "APIs for inserting and querying JSON datasets")
public class DatasetController {

    private final DatasetService datasetService;

    // ── API 1: Insert Record ───────────────────────────────────────────────

    @Operation(summary = "Insert a JSON record into a dataset", description = "Accepts any arbitrary JSON object and persists it under the given dataset name.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Record inserted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid or empty request body")
    })
    @PostMapping("/{datasetName}/record")
    public ResponseEntity<QueryResponseDTO> insertRecord(
            @Parameter(description = "Logical dataset identifier", example = "employee_dataset") @PathVariable String datasetName,
            @Valid @RequestBody InsertRecordRequestDTO request) {

        log.info("POST /api/dataset/{}/record", datasetName);
        QueryResponseDTO response = datasetService.insertRecord(datasetName, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── API 2 & 3: Query Dataset ───────────────────────────────────────────

    @Operation(summary = "Query a dataset", description = """
            Retrieves records from the specified dataset with one of the following modes:
            - Provide `groupBy` to group records by a JSON field.
            - Provide `sortBy` (and optionally `order=asc|desc`) to sort records.
            Exactly one of `groupBy` or `sortBy` must be supplied.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Query executed successfully"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid query parameters"),
            @ApiResponse(responseCode = "404", description = "Dataset not found or empty")
    })
    @GetMapping("/{datasetName}/query")
    public ResponseEntity<QueryResponseDTO> queryDataset(
            @Parameter(description = "Logical dataset identifier", example = "employee_dataset") @PathVariable String datasetName,

            @Parameter(description = "Field name to group records by", example = "department") @RequestParam(required = false) String groupBy,

            @Parameter(description = "Field name to sort records by", example = "age") @RequestParam(required = false) String sortBy,

            @Parameter(description = "Sort direction: asc or desc (default: asc)", example = "asc") @RequestParam(required = false, defaultValue = "asc") String order) {

        log.info("GET /api/dataset/{}/query groupBy='{}' sortBy='{}' order='{}'",
                datasetName, groupBy, sortBy, order);

        boolean hasGroupBy = StringUtils.hasText(groupBy);
        boolean hasSortBy = StringUtils.hasText(sortBy);

        if (!hasGroupBy && !hasSortBy) {
            throw new CustomException(HttpStatus.BAD_REQUEST,
                    "At least one query parameter ('groupBy' or 'sortBy') must be provided");
        }
        if (hasGroupBy && hasSortBy) {
            throw new CustomException(HttpStatus.BAD_REQUEST,
                    "Only one of 'groupBy' or 'sortBy' may be specified per request");
        }
        if (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc")) {
            throw new CustomException(HttpStatus.BAD_REQUEST,
                    "Invalid 'order' value: must be 'asc' or 'desc'");
        }

        QueryResponseDTO response = hasGroupBy
                ? datasetService.queryGroupBy(datasetName, groupBy)
                : datasetService.querySortBy(datasetName, sortBy, order);

        return ResponseEntity.ok(response);
    }
}
