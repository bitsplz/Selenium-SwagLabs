package pageobjects.swaglabs;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LoginPage extends BasePage {
    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BUTTON = By.className("submit-button");
    private static final By ERROR_MESSAGE = By.tagName("h3");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void login(String username, String password, boolean enterKey) {
        driver.findElement(USERNAME).sendKeys(username);
        driver.findElement(PASSWORD).sendKeys(password);
        if (enterKey) {
            driver.findElement(LOGIN_BUTTON).sendKeys(Keys.ENTER);
        } else {
            driver.findElement(LOGIN_BUTTON).click();
        }
    }

    public WebElement getErrorMessage() {
        return driver.findElement(ERROR_MESSAGE);
    }

    public String getErrorMessageText() {
        return getErrorMessage().getText();
    }
}
