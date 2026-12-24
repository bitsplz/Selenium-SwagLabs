package pageobjects.swaglabs;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ProductPage extends BasePage {
    private static final By PRODUCT_NAME = By.cssSelector(".inventory_details_name.large_size");
    private static final By ADD_TO_CART_BUTTON = By.cssSelector("button.btn_primary.btn_inventory");
    private static final By REMOVE_FROM_CART_BUTTON = By.cssSelector("button.btn_secondary.btn_inventory");
    private static final By PRODUCT_PRICE = By.className("inventory_details_price");

    public ProductPage(WebDriver driver) {
        super(driver);
    }
    public String getProductName() {
        return waits.untilVisible(PRODUCT_NAME).getText();
    }

    public WebElement getAddToCartButton() {
        return waits.untilClickable(ADD_TO_CART_BUTTON);
    }

    public WebElement getRemoveFromCartButton() {
        return waits.untilClickable(REMOVE_FROM_CART_BUTTON);
    }

    public String getProductPrice() {
        String price = waits.untilVisible(PRODUCT_PRICE).getText();
        return price.substring(1);
    }
}
