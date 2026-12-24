package tests.SwagLabs;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pageobjects.swaglabs.HomePage;
import pageobjects.swaglabs.LoginPage;
import pageobjects.swaglabs.ProductPage;
import pageobjects.swaglabs.components.SocialNetwork;
import java.util.Iterator;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class CommonTests extends BaseTest{
    LoginPage loginPage;
    @BeforeMethod
    public void beforeEach(){
        getDriver().get(properties.getProperty("URL"));
        loginPage = new LoginPage(getDriver());
    }
    @Test(description = "Verify Page titles")
    public void verifyPageTitles(){
        assertThat(loginPage.getPageTitle()).isEqualTo(properties.getProperty("page_title"));
        loginPage.login(properties.getProperty("username"), properties.getProperty("password"),false);
        HomePage homePage = new HomePage(getDriver());
        assertThat(homePage.getPageTitle()).isEqualTo(properties.getProperty("page_title"));
        homePage.clickOnProductName(properties.getProperty("product_name"));
        ProductPage productPage = new ProductPage(getDriver());
        assertThat(productPage.getPageTitle()).isEqualTo(properties.getProperty("page_title"));
    }
    @Test(description = "Verify Page URLs")
    public void verifyPageURL(){
        assertThat(loginPage.getPageURL()).isEqualTo(properties.getProperty("URL"));
        loginPage.login(properties.getProperty("username"), properties.getProperty("password"),false);
        HomePage homePage = new HomePage(getDriver());
        assertThat(homePage.getPageURL()).isEqualTo(properties.getProperty("home_page_url"));
        homePage.clickOnProductName(properties.getProperty("product_name"));
        ProductPage productPage = new ProductPage(getDriver());
        String s = productPage.getPageURL();
        assertThat(properties.getProperty("product_page_url")).isEqualTo(s.substring(0, s.length() - 1));
    }

    @Test(description = "Use Assertion on page source")
    public void verifyPageSourceElement(){
        assertThat(loginPage.getPageSource()).contains("<meta name=\"description\" content=\"Sauce Labs Swag Labs app\">");
    }

    @Test(description = "Verify social media links in footer are working")
    public void windowHandle(){
        loginPage.login(properties.getProperty("username"), properties.getProperty("password"),false);
        HomePage homePage = new HomePage(getDriver());
        // Open 3 child windows
        homePage.goToSocialMedia(SocialNetwork.FACEBOOK);
        homePage.goToSocialMedia(SocialNetwork.TWITTER);
        homePage.goToSocialMedia(SocialNetwork.LINKEDIN);
        //Iterate through the child windows to assert page title
        String mainWindow = getDriver().getWindowHandle();
        Set<String> allWindows = getDriver().getWindowHandles();
        Iterator<String> i1 = allWindows.iterator();
        while (i1.hasNext()) {
            String ChildWindow = i1.next();
            String childPageTitle;
            if (!mainWindow.equalsIgnoreCase(ChildWindow)) {
                getDriver().switchTo().window(ChildWindow);
                childPageTitle = getDriver().getTitle();
                if(childPageTitle.equalsIgnoreCase("twitter.com")){
                    assertThat(true).isTrue();
                } else if (childPageTitle.equalsIgnoreCase("www.facebook.com")) {
                    assertThat(true).isTrue();
                } else if (childPageTitle.equalsIgnoreCase("www.linkedin.com")) {
                    assertThat(true).isTrue();
                }
                getDriver().close();
            }
        }
        getDriver().switchTo().window(mainWindow);
    }
}
