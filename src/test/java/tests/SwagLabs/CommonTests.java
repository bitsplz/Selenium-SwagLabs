package tests.SwagLabs;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pageobjects.swaglabs.HomePage;
import pageobjects.swaglabs.LoginPage;
import pageobjects.swaglabs.ProductPage;
import pageobjects.swaglabs.components.SocialNetwork;
import pageobjects.swaglabs.components.Waits;
import utils.ReportingListener;

import java.util.Iterator;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Listeners(ReportingListener.class)
@Epic("Swag Labs")
@Feature("Navigation and browser behavior")
@Severity(SeverityLevel.NORMAL)
public class CommonTests extends BaseTest{
    private LoginPage openLoginPage() {
        getDriver().get(properties.getProperty("URL"));
        return new LoginPage(getDriver());
    }
    @Test(groups = {"regression", "authenticated"}, description = "Verify Page titles")
    public void verifyPageTitles(){
        LoginPage loginPage = openLoginPage();
        assertThat(loginPage.getPageTitle()).isEqualTo(properties.getProperty("page_title"));
        loginPage.login(properties.getProperty("username"), properties.getProperty("password"),false);
        HomePage homePage = new HomePage(getDriver());
        assertThat(homePage.getPageTitle()).isEqualTo(properties.getProperty("page_title"));
        homePage.clickOnProductName(properties.getProperty("product_name"));
        ProductPage productPage = new ProductPage(getDriver());
        assertThat(productPage.getPageTitle()).isEqualTo(properties.getProperty("page_title"));
    }
    @Test(groups = {"regression", "authenticated"}, description = "Verify Page URLs")
    public void verifyPageURL(){
        LoginPage loginPage = openLoginPage();
        assertThat(loginPage.getPageURL()).isEqualTo(properties.getProperty("URL"));
        loginPage.login(properties.getProperty("username"), properties.getProperty("password"),false);
        HomePage homePage = new HomePage(getDriver());
        assertThat(homePage.getPageURL()).isEqualTo(properties.getProperty("home_page_url"));
        homePage.clickOnProductName(properties.getProperty("product_name"));
        ProductPage productPage = new ProductPage(getDriver());
        String s = productPage.getPageURL();
        assertThat(properties.getProperty("product_page_url")).isEqualTo(s.substring(0, s.length() - 1));
    }

    @Test(groups = "regression", description = "Use Assertion on page source")
    public void verifyPageSourceElement(){
        LoginPage loginPage = openLoginPage();
        assertThat(loginPage.getPageSource()).contains("<meta name=\"description\" content=\"Sauce Labs Swag Labs app\">");
    }

    @Test(groups = {"regression", "authenticated"},
            description = "Verify social media links in footer are working")
    public void windowHandle(){
        LoginPage loginPage = openLoginPage();
        loginPage.login(properties.getProperty("username"), properties.getProperty("password"),false);
        HomePage homePage = new HomePage(getDriver());
        Set<String> expectedTitles = Set.of("twitter.com", "www.facebook.com", "www.linkedin.com");
        Waits waits = new Waits(getDriver());
        // Open 3 child windows
        homePage.goToSocialMedia(SocialNetwork.FACEBOOK);
        homePage.goToSocialMedia(SocialNetwork.TWITTER);
        homePage.goToSocialMedia(SocialNetwork.LINKEDIN);
        waits.untilWindowCount(4);
        String mainWindow = getDriver().getWindowHandle();
        Set<String> allWindows = getDriver().getWindowHandles();
        Iterator<String> i1 = allWindows.iterator();
        while (i1.hasNext()) {
            String ChildWindow = i1.next();
            String childPageTitle;
            if (!mainWindow.equalsIgnoreCase(ChildWindow)) {
                getDriver().switchTo().window(ChildWindow);
                childPageTitle = waits.untilTitleIn(expectedTitles);
                assertThat(expectedTitles).contains(childPageTitle);
                getDriver().close();
            }
        }
        getDriver().switchTo().window(mainWindow);
    }
}
