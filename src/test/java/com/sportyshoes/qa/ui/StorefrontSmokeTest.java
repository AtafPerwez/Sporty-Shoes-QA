package com.sportyshoes.qa.ui;

import com.sportyshoes.qa.config.TestConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

/** Contract-based smoke checks. The app should expose the documented data-testid hooks. */
public class StorefrontSmokeTest extends UiTestBase {
    private WebDriverWait wait;
    @BeforeEach void openStore() { startBrowser(); wait = new WebDriverWait(driver, Duration.ofSeconds(12)); driver.get(TestConfig.baseUrl()); }
    private WebElement visible(String id) { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='" + id + "']"))); }

    @Test void homeAndProductListingRender() {
        assertTrue(wait.until(d -> !d.getTitle().isBlank()), "Home page should set a document title");
        assertTrue(visible("product-list").isDisplayed());
        assertTrue(driver.findElements(By.cssSelector("[data-testid='product-card']")).size() > 0, "At least one product card should render");
        WebElement first = driver.findElement(By.cssSelector("[data-testid='product-card'] a"));
        first.click();
        assertTrue(visible("product-detail").isDisplayed());
        assertTrue(visible("product-name").getText().length() > 0);
    }

    @Test void registrationLoginAndDashboardPagesRender() {
        driver.get(TestConfig.baseUrl() + "/register");
        assertTrue(visible("registration-form").isDisplayed());
        driver.get(TestConfig.baseUrl() + "/login");
        assertTrue(visible("login-form").isDisplayed());
        driver.get(TestConfig.baseUrl() + "/dashboard");
        // Authenticated test runs may land on login; either state must be explicit.
        assertTrue(driver.findElements(By.cssSelector("[data-testid='dashboard']")).size() > 0 || driver.findElements(By.cssSelector("[data-testid='login-form']")).size() > 0,
                "Dashboard route should show dashboard or redirect to login");
    }

    @Test void cartPageIsReachable() {
        driver.get(TestConfig.baseUrl() + "/cart");
        assertTrue(visible("cart").isDisplayed());
    }

    @Test void accountAndOrderRoutesHaveExplicitStates() {
        for (String route : new String[]{"/profile", "/orders", "/checkout"}) {
            driver.get(TestConfig.baseUrl() + route);
            boolean pageVisible = wait.until(d -> d.findElements(By.cssSelector("[data-testid='login-form']")).size() > 0
                    || d.findElements(By.cssSelector("[data-testid='dashboard']")).size() > 0
                    || d.findElements(By.cssSelector("[data-testid='profile-form']")).size() > 0
                    || d.findElements(By.cssSelector("[data-testid='order-history']")).size() > 0
                    || d.findElements(By.cssSelector("[data-testid='checkout']")).size() > 0);
            assertTrue(pageVisible, "Route " + route + " should render its page or require login explicitly");
        }
    }
}
