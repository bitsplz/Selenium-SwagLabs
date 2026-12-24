package pageobjects.swaglabs.components;

import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

public final class FooterSocialLinks {
    private final WebDriver driver;

    public FooterSocialLinks(WebDriver driver) {
        this.driver = driver;
    }

    public void openInNewWindow(SocialNetwork network) {
        new Actions(driver)
                .keyDown(Keys.SHIFT)
                .click(driver.findElement(network.locator()))
                .keyUp(Keys.SHIFT)
                .perform();
    }
}
