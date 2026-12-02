package ru.otus.listener;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import ru.otus.driver.DriverManager;

/**
 * JUnit-расширение: логирование жизненного цикла тестов
 * и снятие скриншота при падении теста.
 * <p>
 * Скриншот снимается сразу после завершения тестового метода
 * (до закрытия браузера в @AfterEach) и сохраняется в {@code target/screenshots}.
 */
public class TestListener implements TestWatcher, AfterTestExecutionCallback {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");

    @Override
    public void afterTestExecution(ExtensionContext context) {
        Optional<Throwable> failure = context.getExecutionException();
        if (failure.isPresent()) {
            LOG.error("Тест ПРОВАЛЕН: {}. Причина: {}", context.getDisplayName(), failure.get().getMessage());
            takeScreenshot(context);
        }
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        LOG.info("Тест ПРОЙДЕН: {}", context.getDisplayName());
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        // Скриншот уже снят в afterTestExecution, пока браузер открыт.
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        LOG.warn("Тест ОТКЛЮЧЁН: {}. Причина: {}", context.getDisplayName(), reason.orElse("не указана"));
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        LOG.warn("Тест ПРЕРВАН: {}", context.getDisplayName());
    }

    /**
     * Делает скриншот текущего состояния браузера и сохраняет его на диск.
     *
     * @param context контекст упавшего теста
     */
    private void takeScreenshot(ExtensionContext context) {
        try {
            WebDriver driver = DriverManager.getDriver();
            if (!(driver instanceof TakesScreenshot takesScreenshot)) {
                LOG.warn("Скриншот недоступен: драйвер не поддерживает снимки экрана");
                return;
            }
            Files.createDirectories(SCREENSHOT_DIR);
            String timestamp = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss").format(LocalDateTime.now());
            String testName = sanitize(context.getRequiredTestMethod().getName());
            Path file = SCREENSHOT_DIR.resolve(testName + "_" + timestamp + ".png");
            Files.write(file, takesScreenshot.getScreenshotAs(OutputType.BYTES));
            LOG.info("Скриншот сохранён: {}", file.toAbsolutePath());
        } catch (Exception e) {
            LOG.error("Не удалось сохранить скриншот", e);
        }
    }

    /**
     * Убирает из имени теста недопустимые для имени файла символы.
     *
     * @param name исходное имя
     * @return безопасное имя файла
     */
    private String sanitize(String name) {
        return name.replaceAll("[^A-Za-zА-Яа-я0-9_.-]", "_");
    }
}
