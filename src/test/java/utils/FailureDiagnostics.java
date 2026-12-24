package utils;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class FailureDiagnostics {
    private static final Logger LOGGER = LoggerFactory.getLogger(FailureDiagnostics.class);
    private static final Set<String> SAFE_HOSTS = Set.of("saucedemo.com", "www.saucedemo.com");

    private FailureDiagnostics() {
    }

    public static void capture(WebDriver driver) {
        if (driver == null) {
            return;
        }

        LOGGER.info("Capturing browser diagnostics for a failed test");
        try {
            String currentUrl = driver.getCurrentUrl();
            boolean safeDataFixture = currentUrl.startsWith("data:text/html,")
                    && Boolean.getBoolean("report.screenshots.allowDataUrl");
            String host = safeDataFixture ? null : URI.create(currentUrl).getHost();
            boolean safeHost = host != null && SAFE_HOSTS.contains(host.toLowerCase(Locale.ROOT));
            if (!safeHost && !safeDataFixture) {
                LOGGER.info("Skipping browser diagnostics for a non-allowlisted host");
                return;
            }

            if (Boolean.parseBoolean(System.getProperty("report.screenshot.onFailure", "true"))
                    && driver instanceof TakesScreenshot screenshotDriver) {
                redactEditableFields(driver);
                byte[] screenshot = screenshotDriver.getScreenshotAs(OutputType.BYTES);
                attach("Failure screenshot (editable fields cleared)", "image/png", screenshot, "png");
            }
            if (Boolean.parseBoolean(System.getProperty("report.browserLogs.onFailure", "false"))) {
                attachBrowserLogs(driver);
            }
        } catch (RuntimeException exception) {
            LOGGER.warn("Browser diagnostics capture failed ({})", exception.getClass().getSimpleName());
        }
    }

    private static void redactEditableFields(WebDriver driver) {
        if (driver instanceof JavascriptExecutor javascriptExecutor) {
            javascriptExecutor.executeScript("""
                    document.querySelectorAll('input, textarea, [contenteditable="true"]').forEach(element => {
                      if ('value' in element) element.value = '';
                      element.removeAttribute('value');
                      if (element.isContentEditable) element.textContent = '';
                    });
                    """);
        }
    }

    private static void attachBrowserLogs(WebDriver driver) {
        try {
            List<LogEntry> entries = driver.manage().logs().get(LogType.BROWSER).getAll();
            String safeLogs = entries.stream()
                    .filter(entry -> entry.getLevel().intValue() >= java.util.logging.Level.WARNING.intValue())
                    .limit(100)
                    .map(entry -> PrivacySanitizer.sanitize(entry.getLevel() + " " + entry.getMessage()))
                    .collect(Collectors.joining(System.lineSeparator()));
            if (!safeLogs.isBlank()) {
                attach("Sanitized browser console warnings", "text/plain",
                        safeLogs.getBytes(StandardCharsets.UTF_8), "txt");
            }
        } catch (RuntimeException exception) {
            LOGGER.info("Browser console logs are unavailable ({})", exception.getClass().getSimpleName());
        }
    }

    private static void attach(String name, String contentType, byte[] content, String extension) {
        var lifecycle = Allure.getLifecycle();
        var rootKey = ReportingListener.activeTestKey().or(() -> lifecycle.getCurrentRootKey());
        if (rootKey.isEmpty()) {
            LOGGER.warn("No active Allure test was available for diagnostics attachment");
            return;
        }
        lifecycle.addAttachment(rootKey.get(), name, contentType,
                new ByteArrayInputStream(content), AttachmentOptions.withFileExtension(extension));
    }
}
