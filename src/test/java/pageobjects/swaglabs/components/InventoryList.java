package pageobjects.swaglabs.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public final class InventoryList {
    private final WebDriver driver;

    public InventoryList(WebDriver driver) {
        this.driver = driver;
    }

    public void openProduct(String productName) {
        String text = xpathLiteral(productName);
        driver.findElement(By.xpath(
                "//div[@class='inventory_item_label']/a/div[normalize-space(.)=" + text + "]")).click();
    }

    public WebElement getAddToCartButton(int itemPosition) {
        return driver.findElement(By.xpath(
                "//div[@class='inventory_list']/div[" + itemPosition
                        + "]/div[@class='inventory_item_description']/div[@class='pricebar']"
                        + "/button[@class='btn btn_primary btn_small btn_inventory']"));
    }

    public WebElement getRemoveFromCartButton(int itemPosition) {
        return driver.findElement(By.xpath(
                "//div[@class='inventory_list']/div[" + itemPosition
                        + "]/div[@class='inventory_item_description']/div[@class='pricebar']"
                        + "/button[@class='btn btn_secondary btn_small btn_inventory']"));
    }

    private static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        String[] parts = value.split("'", -1);
        StringBuilder literal = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                literal.append(", \"'\", ");
            }
            literal.append("'").append(parts[i]).append("'");
        }
        return literal.append(")").toString();
    }
}
