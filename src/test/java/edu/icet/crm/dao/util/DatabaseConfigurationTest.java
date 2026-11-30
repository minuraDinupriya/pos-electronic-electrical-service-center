package edu.icet.crm.dao.util;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.hibernate.cfg.AvailableSettings.PASS;
import static org.hibernate.cfg.AvailableSettings.URL;
import static org.hibernate.cfg.AvailableSettings.USER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseConfigurationTest {
    @Test
    void usesLocalDatabaseByDefault() {
        Map<String, Object> settings = DatabaseConfiguration.hibernateSettings(
                Map.of("POS_DB_USERNAME", "test-user", "POS_DB_PASSWORD", ""));

        assertEquals("jdbc:mysql://localhost:3306/electronic_service_center", settings.get(URL));
        assertEquals("test-user", settings.get(USER));
        assertEquals("", settings.get(PASS));
    }

    @Test
    void acceptsExplicitJdbcUrl() {
        String url = "jdbc:mysql://localhost:3307/test_schema";
        Map<String, Object> settings = DatabaseConfiguration.hibernateSettings(
                Map.of("POS_DB_USERNAME", "test-user", "POS_DB_PASSWORD", "", "POS_DB_URL", url));

        assertEquals(url, settings.get(URL));
    }

    @Test
    void reportsMissingConfigurationBeforeConnecting() {
        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> DatabaseConfiguration.hibernateSettings(Map.of("POS_DB_USERNAME", "test-user")));
        assertTrue(failure.getMessage().contains("POS_DB_PASSWORD"));
    }

    @Test
    void rejectsBlankJdbcUrl() {
        assertThrows(IllegalStateException.class, () -> DatabaseConfiguration.hibernateSettings(
                Map.of("POS_DB_USERNAME", "test-user", "POS_DB_PASSWORD", "", "POS_DB_URL", " ")));
    }
}
