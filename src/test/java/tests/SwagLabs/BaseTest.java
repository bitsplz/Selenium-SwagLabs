package tests.SwagLabs;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import utils.DriverFactory;
import utils.EnvironmentConfiguration;
import utils.ReportingListener;
import workflows.SwagLabsWorkflows;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Properties;

public class BaseTest {
    protected final Properties properties = EnvironmentConfiguration.load();

    @BeforeMethod(alwaysRun = true)
    public void setupBeforeTest(Method testMethod) {
        Test test = testMethod.getAnnotation(Test.class);
        if (test != null && Arrays.asList(test.groups()).contains("authenticated")) {
            EnvironmentConfiguration.requireSecret(
                    properties, "password", "SWAGLABS_PASSWORD", "swaglabs.password");
        }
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
