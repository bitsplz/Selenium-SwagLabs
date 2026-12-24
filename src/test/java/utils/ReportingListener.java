package utils;

import io.qameta.allure.Allure;
import io.qameta.allure.AllureExternalKey;
import io.qameta.allure.model.Parameter;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Optional;

public final class ReportingListener implements ITestListener, IInvokedMethodListener, ISuiteListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(ReportingListener.class);
    private static final ThreadLocal<AllureExternalKey> ACTIVE_TEST_KEY = new ThreadLocal<>();

    @Override
    public void onStart(ISuite suite) {
        writeEnvironment(suite);
    }

    @Override
    public void onStart(ITestContext context) {
        MDC.put("suite", PrivacySanitizer.sanitize(context.getSuite().getName()));
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        MDC.put("suite", PrivacySanitizer.sanitize(result.getTestContext().getSuite().getName()));
        MDC.put("test", testName);
        var lifecycle = Allure.getLifecycle();
        lifecycle.updateTest(test -> test.setParameters(new ArrayList<Parameter>()));
        ACTIVE_TEST_KEY.remove();
        lifecycle.getCurrentRootKey().ifPresent(ACTIVE_TEST_KEY::set);
        LOGGER.info("Starting test");
    }

    static Optional<AllureExternalKey> activeTestKey() {
        return Optional.ofNullable(ACTIVE_TEST_KEY.get());
    }

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod()) {
            recordBrowser(DriverFactory.getDriver(), true);
        }
    }

    public static void recordBrowserContext(WebDriver driver) {
        recordBrowser(driver, false);
    }

    private static void recordBrowser(WebDriver driver, boolean addAllureParameter) {
        if (driver instanceof HasCapabilities hasCapabilities) {
            Capabilities capabilities = hasCapabilities.getCapabilities();
            String browser = capabilities.getBrowserName();
            String version = capabilities.getBrowserVersion();
            String browserContext = browser + (version == null || version.isBlank() ? "" : " " + version);
            String safeBrowserContext = PrivacySanitizer.sanitize(browserContext);
            MDC.put("browser", safeBrowserContext);
            if (addAllureParameter) {
                activeTestKey().ifPresent(key -> Allure.getLifecycle().updateTest(key, test ->
                        test.getParameters().add(new Parameter().setName("browser").setValue(safeBrowserContext))));
            }
            writeBrowserEnvironment(browser, version);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        logFinished(result, "PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        logFinished(result, "FAILED");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        logFinished(result, "SKIPPED");
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod() && result.getStatus() == ITestResult.FAILURE) {
            FailureDiagnostics.capture(DriverFactory.getDriver());
        }
        if (result.getThrowable() != null) {
            result.setThrowable(PrivacySanitizer.sanitize(result.getThrowable()));
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        MDC.remove("suite");
    }

    private static void logFinished(ITestResult result, String status) {
        long durationMillis = Math.max(0, result.getEndMillis() - result.getStartMillis());
        LOGGER.info("Finished test status={} durationMs={}", status, durationMillis);
        MDC.remove("test");
        MDC.remove("browser");
        MDC.remove("suite");
        ACTIVE_TEST_KEY.remove();
    }

    private static void writeEnvironment(ISuite suite) {
        Path resultsDirectory = resultsDirectory();
        try {
            Files.createDirectories(resultsDirectory);
            Properties environment = new Properties();
            environment.setProperty("Test runner", "TestNG");
            environment.setProperty("Java version", System.getProperty("java.version", "unknown"));
            environment.setProperty("Operating system", System.getProperty("os.name", "unknown"));
            environment.setProperty("Application environment",
                    EnvironmentConfiguration.load().getProperty("app.environment"));
            environment.setProperty("Test suite", PrivacySanitizer.sanitize(suite.getName()));
            environment.setProperty("Parallel mode", suite.getXmlSuite().getParallel().name());
            environment.setProperty("Automatic retries", "disabled");
            try (var writer = Files.newBufferedWriter(resultsDirectory.resolve("environment.properties"))) {
                environment.store(writer, "Safe test environment metadata");
            }
        } catch (IOException exception) {
            LOGGER.warn("Could not write Allure environment metadata ({})", exception.getClass().getSimpleName());
        }
    }

    private static synchronized void writeBrowserEnvironment(String browser, String version) {
        Path resultsDirectory = resultsDirectory();
        Path environmentFile = resultsDirectory.resolve("environment.properties");
        try {
            Files.createDirectories(resultsDirectory);
            Properties environment = new Properties();
            if (Files.exists(environmentFile)) {
                try (var reader = Files.newBufferedReader(environmentFile)) {
                    environment.load(reader);
                }
            }
            environment.setProperty("Browser", PrivacySanitizer.sanitize(browser));
            if (version != null && !version.isBlank()) {
                environment.setProperty("Browser version", PrivacySanitizer.sanitize(version));
            }
            try (var writer = Files.newBufferedWriter(environmentFile)) {
                environment.store(writer, "Safe test environment metadata");
            }
        } catch (IOException exception) {
            LOGGER.warn("Could not update Allure browser metadata ({})", exception.getClass().getSimpleName());
        }
    }

    private static Path resultsDirectory() {
        Properties properties = new Properties();
        try (InputStream input = ReportingListener.class.getResourceAsStream("/allure.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException exception) {
            LOGGER.warn("Could not read Allure configuration ({})", exception.getClass().getSimpleName());
        }
        String configuredDirectory = System.getProperty("allure.results.directory");
        if (configuredDirectory == null || configuredDirectory.isBlank()) {
            configuredDirectory = properties.getProperty("allure.results.directory", "target/allure-results");
        }
        return Path.of(configuredDirectory);
    }
}
