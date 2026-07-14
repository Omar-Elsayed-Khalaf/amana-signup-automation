package com.amana.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.locators.RelativeLocator;

/**
 * Screen 4: "Password" — THE ENDPOINT.
 */
public class PasswordPage extends BasePage {

    private static final String SATISFIED_FILL = "#FFFFFF";

    private final By heading = By.xpath("//div[normalize-space(text())='Password' and not(following-sibling::input)and not(preceding-sibling::input)]");
    private final By confirmPasswordField = By.xpath("//div[normalize-space(.)='Confirm Password']/preceding-sibling::input");
    private final By passwordField = RelativeLocator.with(By.xpath("//input")).above(confirmPasswordField);
    private final By passwordFieldShowToggle = RelativeLocator.with(By.xpath("//div[normalize-space(text())='Show']")).toRightOf(passwordField);
    private final By confirmPasswordFieldShowToggle = RelativeLocator.with(By.xpath("//div[normalize-space(text())='Show']")).toRightOf(confirmPasswordField);
    private final By continueButton = RelativeLocator.with(By.xpath("//button[normalize-space()='Continue']")).below(confirmPasswordField);

    private final By ruleLowercase = By.xpath("//div[contains(text(),'Lowercase')]");
    private final By ruleUppercase = By.xpath("//div[contains(text(),'Uppercase')]");
    private final By ruleNumber = By.xpath("//div[contains(text(),'Number')]");
    private final By ruleLength = By.xpath("//div[contains(text(),'character long')]");

    private final By mismatchError = RelativeLocator.with(By.xpath("//div[contains(text(),'Passwords are not matching')]")).below(confirmPasswordField);

    public PasswordPage(WebDriver driver) {
        super(driver);
        waitForScreen(heading);
    }

    // ---------- State ----------

    public boolean isLoaded() {
        return getCurrentUrl().contains("password");
    }

    public boolean arePasswordFieldsVisible() {
        return isVisible(passwordField) && isVisible(confirmPasswordField);
    }

    public boolean arePasswordRulesVisible() {
        return isVisible(ruleLowercase) && isVisible(ruleUppercase) && isVisible(ruleNumber) && isVisible(ruleLength);
    }

    public boolean isPasswordMasked() {
        // masked => attribute type is "password"
        return "password".equals(getAttribute(passwordField, "type"));
    }

    public boolean isConfirmPasswordMasked() {
        return "password".equals(getAttribute(confirmPasswordField, "type"));
    }

    public boolean isPasswordRevealed() {
        String type = getAttribute(passwordField, "type");
        return type == null || !type.equals("password");
    }

    public boolean isConfirmPasswordRevealed() {
        String type = getAttribute(confirmPasswordField, "type");
        return type == null || !type.equals("password");
    }

    public boolean isMismatchErrorShown() {
        return isVisible(mismatchError);
    }

    public String getMismatchErrorText() {
        return getText(mismatchError);
    }

    public boolean isContinueClickable() {
        return isEnabledByAttribute(continueButton);
    }

    // ---------- Rule state (dynamic — synchronizes on the SVG fill) ----------

    /** The state SVG sits in the icon wrapper alongside the rule's label. */
    private By ruleIcon(String ruleLabelText) {
        return By.xpath("//div[contains(text(),'" + ruleLabelText + "')]" + "/ancestor::div[1]//*[name()='svg']");
    }


    private boolean isRuleSatisfied(String ruleLabelText) {
        return hasAttributeValue(ruleIcon(ruleLabelText), "fill", SATISFIED_FILL);
    }

    public boolean isLowercaseSatisfied() { return isRuleSatisfied("Lowercase"); }
    public boolean isUppercaseSatisfied() { return isRuleSatisfied("Uppercase"); }
    public boolean isNumberSatisfied()    { return isRuleSatisfied("Number"); }
    public boolean isLengthSatisfied()    { return isRuleSatisfied("character long"); }


    // ---------- Actions ----------

    public void enterPassword(String password) {
        type(passwordField, password);
    }

    public void enterConfirmPassword(String password) {
        type(confirmPasswordField, password);
    }

    public void clickShowPassword() {
        click(passwordFieldShowToggle);
    }

    public void clickShowConfirmPassword() {
        click(confirmPasswordFieldShowToggle);
    }
}
