package ru.Anton.support.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ApplicationConfig {
    private static volatile ApplicationConfig instance;
    private final Properties props;

    private ApplicationConfig() {
        props = new Properties();
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("config.properties not found");
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    public static ApplicationConfig getInstance() {
        if (instance == null) {
            synchronized (ApplicationConfig.class) {
                if (instance == null) {
                    instance = new ApplicationConfig();
                }
            }
        }
        return instance;
    }

    public String getNotificationProvider() {
        return props.getProperty("notificationProvider", "providera").toLowerCase();
    }

    public boolean isAuditEnabled() {
        return Boolean.parseBoolean(props.getProperty("audit.enabled", "false"));
    }
}