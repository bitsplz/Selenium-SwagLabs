package tests.SwagLabs;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pageobjects.swaglabs.HomePage;
import pageobjects.swaglabs.ProductPage;
import utils.ReportingListener;

import static org.assertj.core.api.Assertions.assertThat;

@Listeners(ReportingListener.class)
@Epic("Swag Labs")
@Feature("Inventory")
@Severity(SeverityLevel.CRITICAL)
public class HomePageTests extends BaseTest{
    HomePage homePage;

    @BeforeMethod
    public void beforeEach(){
        homePage = workflows().loginAsStandardUser();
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
        String firstProduct = properties.getProperty("cart.first_product");
        String secondProduct = properties.getProperty("cart.second_product");
        assertThat(homePage.getAddToCart(firstProduct).isDisplayed()).isTrue();
        homePage.clickOnAddToCart(firstProduct);
        assertThat(homePage.getRemoveFromCart(firstProduct).isDisplayed()).isTrue();
        assertThat(homePage.getCartCount()).isEqualTo(1);
        homePage.clickOnAddToCart(secondProduct);
        assertThat(homePage.getCartCount()).isEqualTo(2);
        homePage.resetAppState();
    }
    @Test(description = "Verify product should be removed from cart successfully")
    public void removeFromCart(){
        String firstProduct = properties.getProperty("cart.first_product");
        String secondProduct = properties.getProperty("cart.second_product");
        homePage.clickOnAddToCart(firstProduct);
        homePage.clickOnAddToCart(secondProduct);
        assertThat(homePage.getCartCount()).isEqualTo(2);
        homePage.clickOnRemoveFromCart(secondProduct);
        assertThat(homePage.getCartCount()).isEqualTo(1);
        homePage.resetAppState();
    }
}
