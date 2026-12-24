package tests.SwagLabs;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pageobjects.swaglabs.HomePage;
import pageobjects.swaglabs.LoginPage;
import pageobjects.swaglabs.ProductPage;

import static org.assertj.core.api.Assertions.assertThat;

public class HomePageTests extends BaseTest{
    HomePage homePage;
    LoginPage loginPage;

    @BeforeMethod
    public void beforeEach(){
        getDriver().get(properties.getProperty("URL"));
        loginPage = new LoginPage(getDriver());
        loginPage.login(properties.getProperty("username"), properties.getProperty("password"),false);
        homePage = new HomePage(getDriver());
    }
    @Test(description = "Verify Filter should be applied successfully")
    public void applyFilter(){
        homePage.applyFilter(properties.getProperty("sort_filter"));
        assertThat(homePage.getAppliedFilter()).isEqualTo(properties.getProperty("sort_filter_text"));
    }
    @Test(description = "Verify product page should be opened successfully")
    public void goToProductPage(){
        homePage.clickOnProductName(properties.getProperty("product_name"));
        ProductPage productPage = new ProductPage(getDriver());
        assertThat(productPage.getProductName()).isEqualTo(properties.getProperty("product_name"));
    }
    @Test(description = "Verify product should be added to cart successfully")
    public void addToCart(){
        assertThat(homePage.getAddToCart(3).isDisplayed()).isTrue();
        homePage.clickOnAddToCart(3);
        assertThat(homePage.getRemoveFromCart(3).isDisplayed()).isTrue();
        assertThat(homePage.getCartCount()).isEqualTo(1);
        homePage.clickOnAddToCart(4);
        assertThat(homePage.getCartCount()).isEqualTo(2);
        homePage.resetAppState();
    }
    @Test(description = "Verify product should be removed from cart successfully")
    public void removeFromCart(){
        homePage.clickOnAddToCart(3);
        homePage.clickOnAddToCart(2);
        assertThat(homePage.getCartCount()).isEqualTo(2);
        homePage.clickOnRemoveFromCart(2);
        assertThat(homePage.getCartCount()).isEqualTo(1);
        homePage.resetAppState();
    }
}
