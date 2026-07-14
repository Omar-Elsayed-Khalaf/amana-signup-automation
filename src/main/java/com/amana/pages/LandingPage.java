package com.amana.pages;

import com.amana.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Screen 1: "Already have an account? Login" landing page.
 */
public class LandingPage extends BasePage {

    private final By heading = By.xpath("//div[contains(text(), 'Already have an account? Login')]");
    private final By signUpButton = By.xpath("//div[normalize-space(text())='Sign up']");

    public LandingPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the base URL and returns this page. */
    public void open() {
        driver.get(ConfigReader.getBaseUrl());
        waitForScreen(heading);
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("amana") && isVisible(signUpButton);
    }

    /** Advances to the Email (Open your amana account) screen. */
    public EmailPage clickSignUp() {
        click(signUpButton);
        return new EmailPage(driver);
    }
}
