package pageobjects.swaglabs.components;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public final class AppMenu {
    private static final By OPEN_BUTTON = By.id("react-burger-menu-btn");
    private static final By CLOSE_BUTTON = By.id("react-burger-cross-btn");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");
    private static final By RESET_LINK = By.id("reset_sidebar_link");

    private final WebDriver driver;
    private final Waits waits;

    public AppMenu(WebDriver driver, Waits waits) {
        this.driver = driver;
        this.waits = waits;
    }

    @Step("Log out")
    public void logout() {
        waits.untilClickable(OPEN_BUTTON).click();
        waits.untilVisible(LOGOUT_LINK).click();
    }

    public void resetAppState() {
        waits.untilClickable(OPEN_BUTTON).click();
        waits.untilVisible(RESET_LINK).click();
        driver.findElement(CLOSE_BUTTON).click();
    }
}
