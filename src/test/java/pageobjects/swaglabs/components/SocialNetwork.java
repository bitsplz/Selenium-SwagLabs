package pageobjects.swaglabs.components;

import org.openqa.selenium.By;

public enum SocialNetwork {
    FACEBOOK(By.linkText("Facebook")),
    TWITTER(By.linkText("Twitter")),
    LINKEDIN(By.linkText("LinkedIn"));

    private final By locator;

    SocialNetwork(By locator) {
        this.locator = locator;
    }

    By locator() {
        return locator;
    }
}
