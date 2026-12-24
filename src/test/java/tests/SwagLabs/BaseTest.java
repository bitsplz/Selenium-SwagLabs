package tests.SwagLabs;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;
import utils.DriverFactory;
import utils.UtilsConfig;

import java.util.Properties;

public class BaseTest {
    protected Properties properties;
    protected Properties XPATH;
    protected SoftAssert softAssert;

    @BeforeMethod(alwaysRun = true)
    public void setupBeforeTest() {
        this.properties = UtilsConfig.getProperties("SwagLabs");
        this.XPATH = UtilsConfig.getProperties("xpath");
        this.softAssert = new SoftAssert();
        DriverFactory.startDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void setupAfterTest() {
        DriverFactory.quitDriver();
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
