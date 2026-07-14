package com.amana.tests;

import com.amana.base.BaseTest;
import com.amana.data.TestData;
import com.amana.pages.EmailPage;
import com.amana.pages.LandingPage;
import com.amana.pages.NamePage;
import com.amana.pages.PasswordPage;
import com.amana.utils.EmailGenerator;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

/**
 * End-to-end signup flow until the password page.
 */
public class SignupTest extends BaseTest {

    // ---------- Navigation helpers ----------

    private EmailPage navigateToEmailPage() {
        LandingPage landingPage = new LandingPage(driver);
        landingPage.open();
        return landingPage.clickSignUp();
    }

    private NamePage navigateToNamePage() {
        EmailPage emailPage = navigateToEmailPage();
        emailPage.enterEmail(EmailGenerator.generate());
        return emailPage.submitValidEmail();
    }

    private PasswordPage navigateToPasswordPage() {
        NamePage namePage = navigateToNamePage();
        return namePage.submitName(TestData.FIRST_NAME, TestData.LAST_NAME);
    }

    // ---------- Happy path ----------

    @Test
    public void signupFlowUntilPasswordPage() {
        LandingPage landingPage = new LandingPage(driver);
        landingPage.open();
        assertTrue(landingPage.isLoaded(), "Landing page should load");

        EmailPage emailPage = landingPage.clickSignUp();
        assertTrue(emailPage.isLoaded(), "Email screen should load after Sign up");
        assertTrue(emailPage.isEmailFieldVisible(), "Email field should be visible");
        emailPage.enterEmail(EmailGenerator.generate());

        NamePage namePage = emailPage.submitValidEmail();
        assertTrue(namePage.isLoaded(), "Name screen should load after valid email");
        assertTrue(namePage.areNameFieldsVisible(), "Both name fields should be visible");

        PasswordPage passwordPage = namePage.submitName(TestData.FIRST_NAME, TestData.LAST_NAME);
        assertTrue(passwordPage.isLoaded(), "Password screen should load");

        assertTrue(passwordPage.arePasswordFieldsVisible(), "Both password fields should be visible");
        assertTrue(passwordPage.arePasswordRulesVisible(), "All four password rules should be visible on load");

        assertTrue(passwordPage.isPasswordMasked(), "Password field should be masked by default");
        assertTrue(passwordPage.isConfirmPasswordMasked(), "Confirm password field should be masked by default");

        passwordPage.enterPassword(TestData.STRONG_PASSWORD);
        passwordPage.enterConfirmPassword(TestData.STRONG_PASSWORD);
        assertTrue(passwordPage.isLowercaseSatisfied(), "Lowercase rule should be satisfied");
        assertTrue(passwordPage.isUppercaseSatisfied(), "Uppercase rule should be satisfied");
        assertTrue(passwordPage.isNumberSatisfied(), "Number rule should be satisfied");
        assertTrue(passwordPage.isLengthSatisfied(), "Length rule should be satisfied");

        passwordPage.clickShowPassword();
        assertTrue(passwordPage.isPasswordRevealed(), "Show toggle should reveal password");
        passwordPage.clickShowConfirmPassword();
        assertTrue(passwordPage.isConfirmPasswordRevealed(), "Show toggle should reveal confirm password");

        assertTrue(passwordPage.isContinueClickable(), "Continue should be enabled when all rules met and passwords match");
    }

    // ---------- Email negatives ----------

    @Test
    public void invalidEmailFormatError() {
        EmailPage emailPage = navigateToEmailPage();
        emailPage.enterEmail(TestData.INVALID_EMAIL);
        assertFalse(emailPage.isContinueClickable(), "Continue should be disabled for invalid email");
        assertTrue(emailPage.isValidationErrorShown(), "Invalid email should show an error");
        assertEquals(emailPage.getValidationErrorText(), TestData.INVALID_EMAIL_ERROR,
                "Wrong error message for invalid email format");
    }

    @Test
    public void existingEmailError() {
        EmailPage emailPage = navigateToEmailPage();
        emailPage.enterEmail(TestData.EXISTING_EMAIL);
        emailPage.clickContinue();
        assertTrue(emailPage.isValidationErrorShown(), "Existing email should show an error");
        assertEquals(emailPage.getValidationErrorText(), TestData.EXISTING_EMAIL_ERROR,
                "Wrong error message for existing email");
    }

    // ---------- Name negatives ----------

    @Test
    public void emptyNameFields() {
        NamePage namePage = navigateToNamePage();
        assertFalse(namePage.isContinueClickable(), "Continue should be disabled when both fields are empty");
    }

    @Test(dataProvider = "nameFieldBVA", dataProviderClass = TestData.class)
    public void nameFieldBVA(String firstName, String lastName, boolean expectedValid, String description, String firstNameError, String lastNameError) {
        NamePage namePage = navigateToNamePage();
        namePage.enterFirstName(firstName);
        namePage.enterLastName(lastName);
        assertTrue(namePage.isValidationErrorShown());
        assertEquals(namePage.isContinueClickable(), expectedValid, description);
        if (firstNameError != null) {
            assertEquals(namePage.getFirstNameErrorText(), firstNameError, description);
        }
        if (lastNameError != null) {
            assertEquals(namePage.getLastNameErrorText(), lastNameError, description);
        }
    }

    @Test(dataProvider = "nameFieldInvalidInput", dataProviderClass = TestData.class)
    public void nameFieldInvalidInput(String firstName, String lastName, String firstNameError, String lastNameError, String description) {
        NamePage namePage = navigateToNamePage();
        namePage.enterFirstName(firstName);
        namePage.enterLastName(lastName);
        assertFalse(namePage.isContinueClickable(), description);
        if (firstNameError != null) {
            assertEquals(namePage.getFirstNameErrorText(), firstNameError, description);
        }
        if (lastNameError != null) {
            assertEquals(namePage.getLastNameErrorText(), lastNameError, description);
        }
    }

    // ---------- Password negatives ----------

    // Gradual rule checking — each rule flips green as the satisfying character is typed
    @Test
    public void gradualRuleChecking() {
        PasswordPage passwordPage = navigateToPasswordPage();

        passwordPage.enterPassword("a");
        assertTrue(passwordPage.isLowercaseSatisfied(), "lowercase satisfied after 'a'");

        passwordPage.enterPassword("aS");
        assertTrue(passwordPage.isUppercaseSatisfied(), "uppercase satisfied after 'aS'");

        passwordPage.enterPassword("aS1");
        assertTrue(passwordPage.isNumberSatisfied(), "number satisfied after 'aS1'");

        passwordPage.enterPassword("aSValid1");
        assertTrue(passwordPage.isLengthSatisfied(), "length satisfied at 8 chars");
    }

    // Mismatch — error appears under confirm and Continue is disabled
    @Test
    public void mismatchConfirmPassword_showsErrorAndDisablesContinue() {
        PasswordPage passwordPage = navigateToPasswordPage();
        passwordPage.enterPassword(TestData.STRONG_PASSWORD);
        passwordPage.enterConfirmPassword(TestData.MISMATCH_PASSWORD);
        assertTrue(passwordPage.isMismatchErrorShown(), "Mismatch error should appear");
        assertEquals(passwordPage.getMismatchErrorText(), TestData.PASSWORD_MISMATCH_ERROR,
                "Wrong mismatch error text");
        assertFalse(passwordPage.isContinueClickable(),
                "Continue should be disabled on password mismatch");
    }

    // Password validation — char rules + length boundaries, asserted via Continue button
    @Test(dataProvider = "passwordValidation", dataProviderClass = TestData.class)
    public void passwordValidation(String password, boolean expectedValid, String description) {
        PasswordPage passwordPage = navigateToPasswordPage();
        passwordPage.enterPassword(password);
        passwordPage.enterConfirmPassword(password);
        assertEquals(passwordPage.isContinueClickable(), expectedValid,
                "Continue state wrong for: " + description);
    }
}