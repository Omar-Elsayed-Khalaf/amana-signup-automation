package com.amana.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.locators.RelativeLocator;

/**
 * Screen 2: "Open your amana account" — email address + Continue.
 */
public class EmailPage extends BasePage {

    private final By heading = By.xpath("//div[contains(text(),'Open your amana account')]");
    private final By emailField = By.xpath("//div[normalize-space(.)='Email Address']/preceding-sibling::input[@type='email']");
    private final By continueButton = By.xpath("//button[normalize-space()='Continue']");
    private final By validationError = RelativeLocator.with(By.xpath("//div")).below(emailField);

    public EmailPage(WebDriver driver) {
        super(driver);
        waitForScreen(heading);
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("signup");
    }

    public boolean isEmailFieldVisible() {
        return isVisible(emailField);
    }

    public void enterEmail(String email) {
        type(emailField, email);
    }

    public boolean isValidationErrorShown() {
        return isVisible(validationError);
    }

    public String getValidationErrorText() {
        return getText(validationError);
    }

    public boolean isContinueClickable() {
        return isEnabledByAttribute(continueButton);
    }

    public void clickContinue() {
        click(continueButton);
    }

    /** Advances to the Name screen. */
    public NamePage submitValidEmail() {
        clickContinue();
        return new NamePage(driver);
    }
}
