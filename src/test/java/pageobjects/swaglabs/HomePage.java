package pageobjects.swaglabs;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import pageobjects.swaglabs.components.InventoryList;
import org.openqa.selenium.support.ui.Select;

public class HomePage extends BasePage {
    private static final By FILTER = By.cssSelector("select.product_sort_container");
    private static final By APPLIED_FILTER = By.cssSelector(".right_component > span > span");
    private static final By PAGE_HEADING = By.xpath("//span[contains(text(),'Products')]");

    private final InventoryList inventory;

    public HomePage(WebDriver driver) {
        super(driver);
        this.inventory = new InventoryList(driver, waits);
    }

    @Step("Apply inventory filter")
    public void applyFilter(String value) {
        new Select(waits.untilVisible(FILTER)).selectByValue(value);
    }

    public String getAppliedFilter() {
        return waits.untilVisible(APPLIED_FILTER).getText();
    }

    public String getPageHeading() {
        return waits.untilVisible(PAGE_HEADING).getText();
    }

    @Step("Open product details")
    public void clickOnProductName(String productName) {
        inventory.openProduct(productName);
    }

    public WebElement getAddToCart(String productName) {
        return inventory.getAddToCartButton(productName);
    }

    public void clickOnAddToCart(String productName) {
        getAddToCart(productName).click();
    }

    public WebElement getRemoveFromCart(String productName) {
        return inventory.getRemoveFromCartButton(productName);
    }

    public void clickOnRemoveFromCart(String productName) {
        getRemoveFromCart(productName).click();
    }
}
