package pageobjects.swaglabs.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.TimeoutConfiguration;

import java.util.Set;

public final class Waits {
    private static final TimeoutConfiguration TIMEOUTS = TimeoutConfiguration.load();
    private final WebDriverWait wait;

    public Waits(WebDriver driver) {
        this.wait = new WebDriverWait(driver, TIMEOUTS.explicitWait());
    }

    public WebElement untilVisible(By locator) {
        return wait.withMessage(() -> "Timed out waiting for visible element: " + locator)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement untilClickable(By locator) {
        return wait.withMessage(() -> "Timed out waiting for clickable element: " + locator)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void untilWindowCount(int expectedCount) {
        wait.withMessage(() -> "Timed out waiting for " + expectedCount + " browser windows")
                .until(ExpectedConditions.numberOfWindowsToBe(expectedCount));
    }

    public String untilTitleIn(Set<String> expectedTitles) {
        return wait.withMessage(() -> "Timed out waiting for browser title in: " + expectedTitles)
                .until(driver -> {
                    String title = driver.getTitle().toLowerCase(java.util.Locale.ROOT);
                    return expectedTitles.contains(title) ? title : null;
                });
    }
}
