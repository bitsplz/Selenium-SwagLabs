package workflows;

import org.openqa.selenium.WebDriver;
import pageobjects.swaglabs.HomePage;
import pageobjects.swaglabs.LoginPage;

import java.util.Properties;

public final class SwagLabsWorkflows {
    private final WebDriver driver;
    private final Properties configuration;

    public SwagLabsWorkflows(WebDriver driver, Properties configuration) {
        this.driver = driver;
        this.configuration = configuration;
    }

    public HomePage loginAsStandardUser() {
        driver.get(configuration.getProperty("URL"));
        new LoginPage(driver).login(
                configuration.getProperty("username"),
                configuration.getProperty("password"),
                false);
        return new HomePage(driver);
    }
}
