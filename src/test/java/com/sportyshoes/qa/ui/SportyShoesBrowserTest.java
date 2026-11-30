package com.sportyshoes.qa.ui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import com.sportyshoes.app.SportyShoesApplication;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = SportyShoesApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SportyShoesBrowserTest extends UiTestBase {
    @LocalServerPort int port;
    private WebDriverWait wait;
    private String base;

    @BeforeEach void openApp() {
        startBrowser(); wait = new WebDriverWait(driver, Duration.ofSeconds(15)); base = "http://localhost:" + port;
        driver.get(base + "/");
    }

    @Test void homeAndProductDetailRender() {
        boolean titleReady = wait.until(d -> d.getTitle().contains("Sporty Shoes"));
        assertTrue(titleReady);
        assertTrue(driver.findElements(By.cssSelector("[data-testid='product-card']")).size() >= 3);
        driver.findElement(By.cssSelector("[data-testid='product-card'] a")).click();
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='product-detail']"))).isDisplayed());
        assertEquals("Sprint Pro Runner", driver.findElement(By.cssSelector("[data-testid='product-name']")).getText());
    }

    @Test void userCanRegisterLoginEditProfileAddToCartAndCheckout() {
        String email = "qa-" + UUID.randomUUID() + "@example.test";
        driver.get(base + "/register");
        driver.findElement(By.name("name")).sendKeys("QA Runner");
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys("TestPass123!");
        driver.findElement(By.cssSelector("[data-testid='registration-form'] button")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logout")));

        // Clear the demo session deterministically before exercising the login form.
        // This avoids a timing-sensitive logout navigation between two page loads.
        ((JavascriptExecutor) driver).executeScript("localStorage.removeItem('sportyUser')");
        driver.get(base + "/login");
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys("TestPass123!");
        driver.findElement(By.cssSelector("[data-testid='login-form'] button")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logout")));

        driver.get(base + "/profile");
        var name = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        name.clear();
        name.sendKeys("QA Runner Updated");
        driver.findElement(By.cssSelector("[data-testid='profile-form'] button")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("notice"), "Profile saved"));

        driver.get(base + "/products/1");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("add-to-cart"))).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("notice"), "Added"));
        driver.get(base + "/cart");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='cart']"))).getText().contains("Sprint Pro Runner"));
        driver.findElement(By.id("checkout")).click();
        wait.until(ExpectedConditions.urlContains("/orders"));
        assertTrue(driver.findElement(By.cssSelector("[data-testid='order-history']")).getText().contains("Order placed successfully"));
        driver.get(base + "/cart");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='cart']"))).getText().contains("Your cart is empty"));
    }

    @Test void profileAndOrderHistoryPagesAreReachable() {
        driver.get(base + "/login");
        driver.findElement(By.name("email")).sendKeys("demo@sporty.test");
        driver.findElement(By.name("password")).sendKeys("DemoPass123!");
        driver.findElement(By.cssSelector("[data-testid='login-form'] button")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logout")));
        driver.get(base + "/profile");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='profile-form']"))).isDisplayed());
        driver.get(base + "/orders");
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='order-history']"))).isDisplayed());
    }
}
