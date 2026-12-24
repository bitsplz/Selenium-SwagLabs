package tests.SwagLabs;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;
import utils.ConfigurationManager;
import utils.DriverFactory;
import utils.ReportingListener;
import workflows.SwagLabsWorkflows;

import java.util.Properties;

public class BaseTest {
    protected final Properties properties = ConfigurationManager.loadProperties("SwagLabs");
    protected SoftAssert softAssert;

    @BeforeMethod(alwaysRun = true)
    public void setupBeforeTest() {
        this.softAssert = new SoftAssert();
        ReportingListener.recordBrowserContext(DriverFactory.startDriver());
    }

    @AfterMethod(alwaysRun = true)
    public void setupAfterTest() {
        DriverFactory.quitDriver();
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    protected SwagLabsWorkflows workflows() {
        return new SwagLabsWorkflows(getDriver(), properties);
    }
}
