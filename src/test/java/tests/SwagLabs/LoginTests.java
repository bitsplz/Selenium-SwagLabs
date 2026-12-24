package tests.SwagLabs;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pageobjects.swaglabs.HomePage;
import pageobjects.swaglabs.LoginPage;
import utils.EnvironmentConfiguration;
import utils.ReportingListener;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

@Listeners(ReportingListener.class)
@Epic("Swag Labs")
@Feature("Authentication")
@Severity(SeverityLevel.BLOCKER)
public class LoginTests extends BaseTest{

    @DataProvider(name="loginCredentials")
    public Object[][] loginCredentials(){
        String password = EnvironmentConfiguration.requireSecret(
                properties, "password", "SWAGLABS_PASSWORD", "swaglabs.password");
        return Arrays.stream(properties.getProperty("login.users").split(","))
                .map(String::trim)
                .map(username -> new Object[]{username, password})
                .toArray(Object[][]::new);
    }

    @BeforeMethod
    public void beforeEach(){
        getDriver().get(properties.getProperty("URL"));
    }
    @Test(dataProvider = "loginCredentials", groups = {"regression", "authenticated"},
            description = "Verify user should Log in Successfully Clicking button")
    public void login(String username, String password){
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(username, password,false);
        assertLoginOutcome(loginPage, username);
    }
    @Test(dataProvider = "loginCredentials", groups = {"regression", "authenticated"},
            description = "Verify user should Log in Successfully pressing Enter")
    public void loginEnter(String username, String password){
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(username, password,true);
        assertLoginOutcome(loginPage, username);
    }

    private void assertLoginOutcome(LoginPage loginPage, String username) {
        if(username.equalsIgnoreCase("locked_out_user")){
            assertThat(loginPage.getErrorMessageText()).isEqualTo("Epic sadface: Sorry, this user has been locked out.");
        }
        else {
            HomePage homePage = new HomePage(getDriver());
            assertThat(homePage.getPageHeading()).isEqualTo("Products");
        }
    }
    @Test(groups = {"regression", "authenticated"},
            description = "Verify user should Log out Successfully", priority = 5)
    public void logout(){
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(properties.getProperty("username"), properties.getProperty("password"),false);
        loginPage.logout();
        String url = getDriver().getCurrentUrl();
        assertThat(url).isEqualTo(properties.getProperty("URL"));
    }
    @Test(groups = {"regression", "authenticated"},
            description = "Verify user should not Log in with invalid email")
    public void loginInvalidEmail(){
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(properties.getProperty("invalid_username"), properties.getProperty("password"),false);
        assertThat(loginPage.getErrorMessage().isDisplayed()).isTrue();
        assertThat(loginPage.getErrorMessageText()).isEqualTo(properties.getProperty("invalid_login_error"));
    }
    @Test(groups = {"regression", "authenticated"},
            description = "Verify user should not Log in with invalid password")
    public void loginInvalidPassword(){
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(properties.getProperty("username"), properties.getProperty("invalid_password"),true);
        assertThat(loginPage.getErrorMessage().isDisplayed()).isTrue();
        assertThat(loginPage.getErrorMessageText()).isEqualTo(properties.getProperty("invalid_login_error"));
    }
}
