package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.remote.CapabilityType;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class DriverFactorySmokeTest {
    @Test(groups = "smoke")
    public void buildsW3CBrowserOptionsForEachSupportedBrowser() {
        for (DriverFactory.Browser browser : DriverFactory.Browser.values()) {
            Capabilities options = DriverFactory.createOptions(browser, true, "stable");

            assertThat(options.getBrowserName()).isNotBlank();
            assertThat(options.getCapability(CapabilityType.BROWSER_VERSION)).isEqualTo("stable");
        }
    }

    @Test(groups = "smoke")
    public void startsAndQuitsAnIsolatedBrowserSession() {
        WebDriver driver = DriverFactory.startDriver();
        try {
            assertThat(DriverFactory.getDriver()).isSameAs(driver);
            assertThat(((HasCapabilities) driver).getCapabilities().getBrowserName()).isNotBlank();
            Dimension windowSize = driver.manage().window().getSize();
            assertThat(windowSize.getWidth()).isEqualTo(configuredDimension(
                    "webdriver.window.width", "WEBDRIVER_WINDOW_WIDTH", 1440));
            assertThat(windowSize.getHeight()).isEqualTo(configuredDimension(
                    "webdriver.window.height", "WEBDRIVER_WINDOW_HEIGHT", 900));
            assertThat(((HasCapabilities) driver).getCapabilities()
                    .getCapability(CapabilityType.BROWSER_VERSION)).isNotNull();
        } finally {
            DriverFactory.quitDriver();
        }

        assertThat(DriverFactory.getDriver()).isNull();
    }

    private static int configuredDimension(String property, String environmentVariable, int defaultValue) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentVariable);
        }
        return value == null || value.isBlank() ? defaultValue : Integer.parseInt(value);
    }
}
