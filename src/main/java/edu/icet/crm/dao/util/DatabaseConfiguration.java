package edu.icet.crm.dao.util;

import java.util.Map;

import static org.hibernate.cfg.AvailableSettings.PASS;
import static org.hibernate.cfg.AvailableSettings.URL;
import static org.hibernate.cfg.AvailableSettings.USER;

final class DatabaseConfiguration {
    static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/electronic_service_center";

    private DatabaseConfiguration() {
    }

    static Map<String, Object> hibernateSettings(Map<String, String> environment) {
        String username = environment.get("POS_DB_USERNAME");
        String password = environment.get("POS_DB_PASSWORD");
        String url = environment.getOrDefault("POS_DB_URL", DEFAULT_URL);

        if (username == null || username.isBlank() || password == null) {
            throw new IllegalStateException("Set POS_DB_USERNAME and POS_DB_PASSWORD before starting the application.");
        }
        if (url.isBlank()) {
            throw new IllegalStateException("POS_DB_URL must be a MySQL JDBC URL when set.");
        }

        return Map.of(URL, url, USER, username, PASS, password);
    }
}
