package com.deepak.datasetengine.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Ensures the dataset_records table and its index exist on application startup.
 * Uses JdbcTemplate so it runs over the established HikariCP connection pool.
 * This avoids relying on spring.sql.init or Hibernate ddl-auto, which are
 * not compatible with PgBouncer/Supavisor transaction poolers.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TableInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        log.info("Ensuring dataset_records table exists...");

        jdbcTemplate.execute(
                """
                        CREATE TABLE IF NOT EXISTS dataset_records (
                            id           BIGSERIAL    PRIMARY KEY,
                            dataset_name VARCHAR(255) NOT NULL,
                            json_data    JSONB        NOT NULL,
                            created_at   TIMESTAMP    NOT NULL DEFAULT NOW()
                        )
                        """);

        jdbcTemplate.execute(
                "CREATE INDEX IF NOT EXISTS idx_dataset_name ON dataset_records (dataset_name)");

        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM dataset_records", Long.class);
        log.info("Table ready. Current row count: {}", count);
    }
}
