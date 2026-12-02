package ru.otus.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Конфигурация тестового фреймворка.
 * <p>
 * Значения читаются из файла {@code config.properties} из classpath.
 * Любое значение можно переопределить системным свойством JVM
 * (например, {@code -Dbrowser=firefox} или {@code -Dheadless=true}),
 * что позволяет запускать тесты с разными параметрами без правки кода.
 * <p>
 * Реализован как потокобезопасный singleton (перечисление).
 */
public enum TestConfig {
    INSTANCE;

    /** Имя файла конфигурации в resources. */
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

    /**
     * Возвращает значение свойства: сначала системное свойство JVM,
     * затем значение из config.properties.
     *
     * @param key имя свойства
     * @return значение свойства
     */
    public String get(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    /** Базовый URL тестируемого приложения. */
    public String baseUrl() {
        return get("base.url");
    }

    /** URL страницы авторизации. */
    public String loginUrl() {
        return baseUrl() + "/login";
    }

    /** URL страницы регистрации. */
    public String registerUrl() {
        return baseUrl() + "/register";
    }

    /** URL страницы со списками желаний. */
    public String wishlistsUrl() {
        return baseUrl() + "/wishlists";
    }

    /** Логин основного тестового пользователя. */
    public String username() {
        return get("user.username");
    }

    /** Пароль основного тестового пользователя. */
    public String password() {
        return get("user.password");
    }

    /** Имя браузера: chrome | firefox | edge. */
    public String browser() {
        return get("browser");
    }

    /** Запускать браузер в headless-режиме. */
    public boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    /** URL удалённого Selenium (Selenoid / Selenium Grid). Пусто — локальный запуск. */
    public String remoteUrl() {
        return get("remote.url", "");
    }

    /** Явное ожидание элементов в секундах. */
    public long timeoutSeconds() {
        return Long.parseLong(get("timeout.seconds"));
    }

    private String get(String key, String defaultValue) {
        String value = get(key);
        return value == null ? defaultValue : value;
    }
}
