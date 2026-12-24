package pageobjects.swaglabs.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public final class InventoryList {
    private final WebDriver driver;
    private final Waits waits;

    public InventoryList(WebDriver driver, Waits waits) {
        this.driver = driver;
        this.waits = waits;
    }

    public void openProduct(String productName) {
        String text = xpathLiteral(productName);
        waits.untilClickable(By.xpath(
                "//div[@class='inventory_item_label']/a/div[normalize-space(.)=" + text + "]")).click();
    }

    public WebElement getAddToCartButton(String productName) {
        return waits.untilVisible(productButton(productName, "btn_primary"));
    }

    public WebElement getRemoveFromCartButton(String productName) {
        return waits.untilVisible(productButton(productName, "btn_secondary"));
    }

    private static By productButton(String productName, String buttonClass) {
        String text = xpathLiteral(productName);
        return By.xpath("//div[@class='inventory_list']/div[contains(@class,'inventory_item')]"
                + "[.//div[contains(@class,'inventory_item_name') and normalize-space(.)=" + text + "]]"
                + "//button[contains(concat(' ', normalize-space(@class), ' '), ' "
                + buttonClass + " ')]");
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
