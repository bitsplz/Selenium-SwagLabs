package pageobjects.swaglabs;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import pageobjects.swaglabs.components.InventoryList;

public class HomePage extends BasePage {
    private static final By FILTER = By.cssSelector("select.product_sort_container");
    private static final By APPLIED_FILTER = By.cssSelector(".right_component > span > span");
    private static final By PAGE_HEADING = By.xpath("//span[contains(text(),'Products')]");

    private final InventoryList inventory;

    public HomePage(WebDriver driver) {
        super(driver);
        this.inventory = new InventoryList(driver);
    }

    public void applyFilter(String value) {
        driver.findElement(FILTER).click();
        driver.findElement(By.cssSelector("select.product_sort_container option[value='" + value + "']")).click();
    }

    public String getAppliedFilter() {
        return driver.findElement(APPLIED_FILTER).getText();
    }

    public String getPageHeading() {
        return driver.findElement(PAGE_HEADING).getText();
    }

    public void clickOnProductName(String productName) {
        inventory.openProduct(productName);
    }

    public WebElement getAddToCart(int index) {
        return inventory.getAddToCartButton(index);
    }

    public void clickOnAddToCart(int index) {
        getAddToCart(index).click();
    }

    public WebElement getRemoveFromCart(int index) {
        return inventory.getRemoveFromCartButton(index);
    }

    public void clickOnRemoveFromCart(int index) {
        getRemoveFromCart(index).click();
    }
}
