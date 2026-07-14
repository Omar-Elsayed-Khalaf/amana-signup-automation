package com.amana.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.locators.RelativeLocator;

/**
 * Screen 3: "Your Name" — first name + last name + Continue.
 */
public class NamePage extends BasePage {

    private final By heading = By.xpath("//div[normalize-space(text())='Your Name']");
    private final By firstNameField = By.xpath("//div[normalize-space(.)='First name']/preceding-sibling::input[@type='text']");
    private final By lastNameField = By.xpath("//div[normalize-space(.)='Last name']/preceding-sibling::input[@type='text']");
    private final By continueButton = RelativeLocator.with(By.xpath("//button[normalize-space()='Continue']")).below(lastNameField);
    private final By firstNameError = RelativeLocator.with(By.xpath("//div")).below(firstNameField);
    private final By lastNameError = RelativeLocator.with(By.xpath("//div")).below(lastNameField);
    private final By serverRateLimitError = RelativeLocator.with(By.xpath("//div[contains(text(), 'requests')]")).below(heading);

    public NamePage(WebDriver driver) {
        super(driver);
        waitForScreen(heading);
    }

    public boolean isLoaded() {
        return getCurrentUrl().contains("name");
    }

    public boolean areNameFieldsVisible() {
        return isVisible(firstNameField) && isVisible(lastNameField);
    }

    public void enterFirstName(String firstName) {
        type(firstNameField, firstName);
    }

    public void enterLastName(String lastName) {
        type(lastNameField, lastName);
    }

    public boolean isValidationErrorShown() {
        return isVisible(firstNameError) || isVisible(lastNameError);
    }

    public String getFirstNameErrorText() {
        return getText(firstNameError);
    }

    public String getLastNameErrorText() {
        return getText(lastNameError);
    }

    public boolean isContinueClickable() {
        return isEnabledByAttribute(continueButton);
    }

    /** Advances to the Password screen. */
    public PasswordPage submitName(String firstName, String lastName) {
        enterFirstName(firstName);
        enterLastName(lastName);
        forceWaitThenClick(continueButton);
        return new PasswordPage(driver);
    }
}
