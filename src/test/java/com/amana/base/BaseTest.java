package com.amana.base;

import com.amana.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Test lifecycle: creates a fresh driver per test method and quits it after.
 *
 * The {browser} parameter comes from testng.xml (Chrome suite / Firefox suite),
 * which flows into DriverFactory. This is how cross-browser execution is driven
 * without touching test code — add a browser by adding a suite parameter.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("chrome") String browser) {
        driver = DriverFactory.createDriver(browser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
