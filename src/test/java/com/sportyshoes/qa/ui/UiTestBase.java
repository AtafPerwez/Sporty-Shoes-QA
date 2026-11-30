package com.sportyshoes.qa.ui;

import com.sportyshoes.qa.config.TestConfig;
import org.junit.jupiter.api.AfterEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.PageLoadStrategy;
import java.time.Duration;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public abstract class UiTestBase {
    protected WebDriver driver;
    protected void startBrowser() {
        try {
            if (TestConfig.browser().equals("firefox")) {
                FirefoxOptions options = new FirefoxOptions(); options.setPageLoadStrategy(PageLoadStrategy.EAGER); if (TestConfig.headless()) options.addArguments("-headless");
                driver = new FirefoxDriver(options);
            } else {
                ChromeOptions options = new ChromeOptions(); options.setPageLoadStrategy(PageLoadStrategy.EAGER); if (TestConfig.headless()) options.addArguments("--headless=new");
                options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1440,1000"); driver = new ChromeDriver(options);
            }
        } catch (WebDriverException e) { throw new IllegalStateException("Could not start " + TestConfig.browser() + ". Install the browser; Selenium Manager resolves its driver.", e); }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(35));
    }
    @AfterEach void stopBrowser() { if (driver != null) driver.quit(); }
}
