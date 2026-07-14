package com.amana.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Creates and configures a WebDriver instance.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createDriver(String browser) {
        WebDriver driver;
        String target = browser == null ? ConfigReader.getBrowser() : browser;

        switch (target.toLowerCase().trim()) {
            case "firefox" -> driver = buildFirefox();
            case "chrome" -> driver = buildChrome();
            default -> throw new IllegalArgumentException("Unsupported browser: " + target);
        }

        driver.manage().window().maximize();
        return driver;
    }

    private static WebDriver buildChrome() {
        ChromeOptions options = new ChromeOptions();
        if (ConfigReader.isHeadless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");
        return new ChromeDriver(options);
    }

    private static WebDriver buildFirefox() {
        FirefoxOptions options = new FirefoxOptions();
        if (ConfigReader.isHeadless()) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1920");
        options.addArguments("--height=1080");
        return new FirefoxDriver(options);
    }
}
