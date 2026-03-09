package com.deepak.datasetengine.dto;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Request DTO for inserting a JSON record into a dataset.
 * <p>
 * The body can be any arbitrary JSON object; Jackson uses
 * {@code @JsonAnySetter} / {@code @JsonAnyGetter} to deserialise /
 * serialise the dynamic fields into a plain {@link Map}.
 */
@Getter
@NoArgsConstructor
@ToString
@Schema(description = "Arbitrary JSON object to insert as a dataset record", example = "{\"id\":1,\"name\":\"John Doe\",\"age\":30,\"department\":\"Engineering\"}")
public class InsertRecordRequestDTO {

    @NotEmpty(message = "Record payload must not be empty")
    private Map<String, Object> fields = new LinkedHashMap<>();

    /** Jackson calls this for every unknown property in the incoming JSON. */
    @JsonAnySetter
    public void addField(String key, Object value) {
        this.fields.put(key, value);
    }

    /**
     * Jackson uses this to serialise back to JSON (for validation error responses).
     */
    @JsonAnyGetter
    public Map<String, Object> getFields() {
        return fields;
    }
}
