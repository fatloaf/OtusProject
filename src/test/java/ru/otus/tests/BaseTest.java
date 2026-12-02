package ru.otus.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;

import ru.otus.config.TestConfig;
import ru.otus.driver.DriverManager;
import ru.otus.listener.TestListener;

/**
 * Базовый класс всех тестов.
 * <p>
 * Отвечает за подготовку и завершение WebDriver, логирование начала/окончания
 * теста и подключение {@link TestListener} (скриншоты и лог результатов).
 */
@ExtendWith(TestListener.class)
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final TestConfig config = TestConfig.INSTANCE;

    /**
     * Инициализирует WebDriver перед каждым тестом
     * и логирует имя запускаемого теста.
     *
     * @param method текущий тестовый метод
     */
    @BeforeEach
    void setUp(TestInfo testInfo) {
        log.info("=== Запуск теста: {} ===", testInfo.getDisplayName());
        DriverManager.getDriver();
    }

    /**
     * Закрывает браузер после каждого теста.
     */
    @AfterEach
    void tearDown() {
        log.info("=== Завершение теста ===");
        DriverManager.quitDriver();
    }
}
