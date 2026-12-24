package pageobjects.swaglabs.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public final class CartSummary {
    private static final By ITEM_COUNT = By.cssSelector("#shopping_cart_container a span");

    private final WebDriver driver;

    public CartSummary(WebDriver driver) {
        this.driver = driver;
    }

    public int getItemCount() {
        return Integer.parseInt(driver.findElement(ITEM_COUNT).getText());
    }

    public List<WebElement> getCountIndicators() {
        return driver.findElements(ITEM_COUNT);
    }
}
