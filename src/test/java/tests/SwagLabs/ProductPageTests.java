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
@Feature("Product details")
@Severity(SeverityLevel.CRITICAL)
public class ProductPageTests extends BaseTest{
    HomePage homePage;
    ProductPage productPage;
    @BeforeMethod
    public void beforeEach(){
        homePage = workflows().loginAsStandardUser();
        homePage.clickOnProductName(properties.getProperty("product_name"));
        productPage = new ProductPage(getDriver());
    }
    @Test(description = "Verify add to cart should work on product page successfully")
    public void addToCartProductPage() {
        productPage.getAddToCartButton().click();
        assertThat(homePage.getCartCount()).isEqualTo(1);
        productPage.resetAppState();
    }
    @Test(description = "Verify remove from cart should work on product page successfully")
    public void removeFromCartProductPage() {
        productPage.getAddToCartButton().click();
        assertThat(homePage.getCartCount()).isEqualTo(1);
        productPage.getRemoveFromCartButton().click();
        assertThat(productPage.getCartCountList()).hasSize(0);
    }
}
