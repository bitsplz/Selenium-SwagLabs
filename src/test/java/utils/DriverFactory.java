package utils;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Locale;

public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver startDriver() {
        if (DRIVER.get() != null) {
            throw new IllegalStateException("A WebDriver session is already active on this thread");
        }

        Browser browser = Browser.from(configuration("webdriver.browser", "WEBDRIVER_BROWSER", "chrome"));
        boolean headless = booleanConfiguration("webdriver.headless", "WEBDRIVER_HEADLESS", false);
        String browserVersion = configuration("webdriver.browserVersion", "WEBDRIVER_BROWSER_VERSION", "");
        int windowWidth = positiveInteger("webdriver.window.width", "WEBDRIVER_WINDOW_WIDTH", 1440);
        int windowHeight = positiveInteger("webdriver.window.height", "WEBDRIVER_WINDOW_HEIGHT", 900);
        Duration pageLoadTimeout = nonNegativeDuration("webdriver.timeout.pageLoad", "WEBDRIVER_PAGE_LOAD_TIMEOUT", 30);
        Duration scriptTimeout = nonNegativeDuration("webdriver.timeout.script", "WEBDRIVER_SCRIPT_TIMEOUT", 10);
        String gridUrl = configuration("webdriver.grid.url", "WEBDRIVER_GRID_URL", "");
        Capabilities options = createOptions(browser, headless, browserVersion);

        WebDriver driver = createSession(browser, options, gridUrl);
        try {
            driver.manage().timeouts().pageLoadTimeout(pageLoadTimeout);
            driver.manage().timeouts().scriptTimeout(scriptTimeout);
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(windowWidth, windowHeight));
            DRIVER.set(driver);
            return driver;
        } catch (RuntimeException | Error exception) {
            try {
                driver.quit();
            } catch (RuntimeException closeException) {
                exception.addSuppressed(closeException);
            }
            throw exception;
        }
    }

    public static WebDriver getDriver() {
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        DRIVER.remove();
        if (driver != null) {
            driver.quit();
        }
    }

    static Capabilities createOptions(Browser browser, boolean headless, String browserVersion) {
        return switch (browser) {
            case CHROME -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                setBrowserVersion(options, browserVersion);
                yield options;
            }
            case FIREFOX -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless");
                }
                setBrowserVersion(options, browserVersion);
                yield options;
            }
            case EDGE -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                setBrowserVersion(options, browserVersion);
                yield options;
            }
        };
    }

    private static WebDriver createSession(Browser browser, Capabilities options, String gridUrl) {
        if (!gridUrl.isBlank()) {
            try {
                URI uri = URI.create(gridUrl);
                if (!uri.isAbsolute() || uri.getHost() == null
                        || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
                    throw new IllegalArgumentException("webdriver.grid.url must be an absolute HTTP(S) URL");
                }
                URL url = uri.toURL();
                return new RemoteWebDriver(url, options);
            } catch (java.net.MalformedURLException exception) {
                throw new IllegalArgumentException("Invalid Selenium Grid URL: " + gridUrl, exception);
            }
        }

        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
        };
    }

    private static void setBrowserVersion(org.openqa.selenium.MutableCapabilities options, String browserVersion) {
        if (!browserVersion.isBlank()) {
            options.setCapability(CapabilityType.BROWSER_VERSION, browserVersion.trim());
        }
    }

    private static String configuration(String property, String environmentVariable, String defaultValue) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentVariable);
        }
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    private static int positiveInteger(String property, String environmentVariable, int defaultValue) {
        String value = configuration(property, environmentVariable, Integer.toString(defaultValue));
        try {
            int parsed = Integer.parseInt(value);
            if (parsed > 0) {
                return parsed;
            }
        } catch (NumberFormatException ignored) {
            // Report the invalid configuration below with its setting name.
        }
        throw new IllegalArgumentException(property + " must be a positive integer");
    }

    private static boolean booleanConfiguration(String property, String environmentVariable, boolean defaultValue) {
        String value = configuration(property, environmentVariable, Boolean.toString(defaultValue));
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return Boolean.parseBoolean(value);
        }
        throw new IllegalArgumentException(property + " must be true or false");
    }

    private static Duration nonNegativeDuration(String property, String environmentVariable, long defaultValue) {
        String value = configuration(property, environmentVariable, Long.toString(defaultValue));
        try {
            long seconds = Long.parseLong(value);
            if (seconds >= 0) {
                return Duration.ofSeconds(seconds);
            }
        } catch (NumberFormatException ignored) {
            // Report the invalid configuration below with its setting name.
        }
        throw new IllegalArgumentException(property + " must be a non-negative number of seconds");
    }

    enum Browser {
        CHROME,
        FIREFOX,
        EDGE;

        static Browser from(String value) {
            try {
                return valueOf(value.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "Unsupported webdriver.browser '" + value + "'. Choose chrome, firefox, or edge.",
                        exception);
            }
        }
    }
}
