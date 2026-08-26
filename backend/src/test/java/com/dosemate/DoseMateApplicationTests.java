package com.dosemate;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Application context integration test.
 *
 * <p>Uses a real MySQL 8.0 container via Testcontainers (not H2),
 * which validates that Flyway migrations are compatible with the target database.
 *
 * <p>This test is the baseline for Milestone 0. Each subsequent milestone
 * will add feature-specific integration tests in their own test classes.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class DoseMateApplicationTests {

    /**
     * A MySQL 8.0 container is started once per test class.
     * {@code @ServiceConnection} automatically configures the Spring datasource
     * to point to this container (Spring Boot 3.1+ feature).
     */
    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
        .withDatabaseName("dosemate_test")
        .withUsername("test_user")
        .withPassword("test_pass")
        .withReuse(false);

    @Test
    void contextLoads() {
        // Verifies that:
        // 1. Spring context starts successfully
        // 2. All @Bean definitions are valid
        // 3. Flyway migrations (V1 + V2) run without error on real MySQL 8.0
        // 4. JPA entity validation passes
        // 5. Quartz scheduler initialises with JDBC job store
    }
}
