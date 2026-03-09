package com.deepak.datasetengine.entity;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * JPA entity representing a single JSON record stored in a logical dataset.
 * <p>
 * The {@code json_data} column uses PostgreSQL's native JSONB type for
 * efficient binary JSON storage, indexing, and querying.
 */
@Entity
@Table(name = "dataset_records", indexes = {
        @Index(name = "idx_dataset_name", columnList = "dataset_name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class DatasetRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dataset_name", nullable = false, length = 255)
    private String datasetName;

    /**
     * The JSON payload stored as a PostgreSQL JSONB column.
     * Mapped via hypersistence-utils so Hibernate writes binary JSON directly.
     */
    @Type(JsonBinaryType.class)
    @Column(name = "json_data", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> jsonData;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
