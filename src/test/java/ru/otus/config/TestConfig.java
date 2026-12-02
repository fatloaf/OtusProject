package ru.otus.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public enum TestConfig {
    INSTANCE;

    private static final String CONFIG_FILE = "/config.properties";

    private final Properties properties = new Properties();

    TestConfig() {
        try (InputStream is = TestConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new IllegalStateException("Не найден файл конфигурации: " + CONFIG_FILE);
            }
            properties.load(is);
        } catch (IOException e) {
            throw new IllegalStateException("Ошибка чтения файла конфигурации " + CONFIG_FILE, e);
        }
    }

    public String get(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    public String baseUrl() {
        return get("base.url");
    }

    public String loginUrl() {
        return baseUrl() + "/login";
    }

    public String registerUrl() {
        return baseUrl() + "/register";
    }

    public String wishlistsUrl() {
        return baseUrl() + "/wishlists";
    }

    public String username() {
        return requireCredentials("user.username", "WISHLIST_USERNAME");
    }

    public String password() {
        return requireCredentials("user.password", "WISHLIST_PASSWORD");
    }

    private String requireCredentials(String propertyKey, String envKey) {
        String value = get(propertyKey);
        if (value == null || value.isBlank()) {
            value = System.getenv(envKey);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Учётные данные не заданы. Укажите их через системное свойство -D"
                    + propertyKey + "=... или переменную окружения " + envKey + "=...");
        }
        return value;
    }

    public String browser() {
        return get("browser");
    }

    public boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public String remoteUrl() {
        String value = get("remote.url");
        return value == null ? "" : value;
    }

    public long timeoutSeconds() {
        return Long.parseLong(get("timeout.seconds"));
    }
}
