package com.deepak.datasetengine.repository;

import com.deepak.datasetengine.entity.DatasetRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link DatasetRecord}.
 * Provides CRUD and dataset-scoped query methods out of the box.
 */
@Repository
public interface DatasetRecordRepository extends JpaRepository<DatasetRecord, Long> {

    /**
     * Retrieves all records belonging to the given logical dataset.
     *
     * @param datasetName the logical dataset identifier
     * @return ordered list of records (insertion order by id)
     */
    List<DatasetRecord> findByDatasetNameOrderByIdAsc(String datasetName);

    /**
     * Checks whether any records exist for the given dataset.
     *
     * @param datasetName the logical dataset identifier
     * @return {@code true} if the dataset is non-empty
     */
    boolean existsByDatasetName(String datasetName);
}
