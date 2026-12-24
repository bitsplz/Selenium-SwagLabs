package tests.SwagLabs;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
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
    private ProductPage openProductPage(HomePage homePage) {
        homePage.clickOnProductName(properties.getProperty("product_name"));
        return new ProductPage(getDriver());
    }
    @Test(groups = {"regression", "authenticated"},
            description = "Verify add to cart should work on product page successfully")
    public void addToCartProductPage() {
        HomePage homePage = workflows().loginAsStandardUser();
        ProductPage productPage = openProductPage(homePage);
        productPage.getAddToCartButton().click();
        assertThat(homePage.getCartCount()).isEqualTo(1);
        productPage.resetAppState();
    }
    @Test(groups = {"regression", "authenticated"},
            description = "Verify remove from cart should work on product page successfully")
    public void removeFromCartProductPage() {
        HomePage homePage = workflows().loginAsStandardUser();
        ProductPage productPage = openProductPage(homePage);
        productPage.getAddToCartButton().click();
        assertThat(homePage.getCartCount()).isEqualTo(1);
        productPage.getRemoveFromCartButton().click();
        assertThat(productPage.getCartCountList()).hasSize(0);
    }
}
