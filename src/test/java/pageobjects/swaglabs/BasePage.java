package pageobjects.swaglabs;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import pageobjects.swaglabs.components.AppMenu;
import pageobjects.swaglabs.components.CartSummary;
import pageobjects.swaglabs.components.FooterSocialLinks;
import pageobjects.swaglabs.components.SocialNetwork;
import pageobjects.swaglabs.components.Waits;

import java.util.List;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final Waits waits;
    private final AppMenu appMenu;
    private final CartSummary cartSummary;
    private final FooterSocialLinks socialLinks;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waits = new Waits(driver);
        this.appMenu = new AppMenu(driver, waits);
        this.cartSummary = new CartSummary(driver, waits);
        this.socialLinks = new FooterSocialLinks(driver);
    }

    public String getPageURL() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getPageSource() {
        return driver.getPageSource();
    }

    public void logout() {
        appMenu.logout();
    }

    public int getCartCount() {
        return cartSummary.getItemCount();
    }

    public List<WebElement> getCartCountList() {
        return cartSummary.getCountIndicators();
    }

    public void resetAppState() {
        appMenu.resetAppState();
    }

    public void goToSocialMedia(SocialNetwork network) {
        socialLinks.openInNewWindow(network);
    }
}
