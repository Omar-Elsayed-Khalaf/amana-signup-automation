package com.amana.pages;

import com.amana.utils.Waiter;
import org.openqa.selenium.*;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final Waiter waiter;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waiter = new Waiter(driver);
    }

    // ---------- Interaction methods ----------

    protected void click(By locator) {
        waiter.waitForClickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement element = waiter.waitForClickable(locator);
        element.click();
        clearField(element);
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        try {
            return waiter.waitForClickable(locator).getText().trim();
        } catch (StaleElementReferenceException e) {
            return waiter.waitForClickable(locator).getText().trim();
        }
    }

    protected String getAttribute(By locator, String attribute) {
        return waiter.waitForVisible(locator).getDomAttribute(attribute);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected void forceWaitThenClick(By button) {
            try {
                Thread.sleep(3000);
                click(button);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (TimeoutException te) {
                click(button);
            }
    }

    protected boolean isEnabledByAttribute(By locator) {
        WebElement element = waiter.waitForVisible(locator);  // wait for it to exist/be visible
        return element.getDomAttribute("disabled") == null;
    }

    // ---------- State queries ----------

    protected boolean isVisible(By locator) {
        try {
            waiter.waitForVisible(locator);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isClickable(By locator) {
        try {
            waiter.waitForClickable(locator);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean hasAttributeValue(By locator, String attribute, String value) {
        try {
            waiter.waitForAttributeValue(locator, attribute, value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    protected void waitForScreen(By locator) {
        waiter.waitForVisible(locator);
    }

    // ---------- Private helpers ----------

    /**
     * Clears a React controlled input via key events.
     * WebElement.clear() empties the DOM value but React re-applies its internal
     * state since it doesn't fire the input events React listens for.
     */
    private void clearField(WebElement element) {
        String existing = element.getDomProperty("value");
        if (existing != null && !existing.isEmpty()) {
            element.sendKeys(Keys.END);
            for (int i = 0; i < existing.length(); i++) {
                element.sendKeys(Keys.BACK_SPACE);
            }
        }
    }
}