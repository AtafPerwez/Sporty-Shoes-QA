package com.sportyshoes.qa.ui;

import com.sportyshoes.qa.config.TestConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/** Read-only browser checks for the publicly supplied Adidas India storefront. */
@Disabled("Reference-only checks against a third-party production storefront; do not use as capstone test target")
class AdidasStorefrontTest extends UiTestBase {
    private WebDriverWait wait;

    @BeforeEach void start() {
        startBrowser();
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    @Test void homepageLoadsAndExposesShoeCatalog() {
        driver.get(TestConfig.baseUrl());
        boolean titleReady = wait.until(d -> d.getTitle().contains("adidas India Official Website"));
        assertTrue(titleReady, "Expected Adidas India home page title");
        assertTrue(driver.findElements(By.cssSelector("a[href='/shoes'], a[href*='/shoes']")).size() > 0,
                "Home page should link to the shoes catalog");
    }

    @Test void shoesCatalogShowsProductsAndProductLinks() {
        driver.get(TestConfig.baseUrl() + "/shoes");
        wait.until(ExpectedConditions.titleContains("Shop Shoes"));
        assertTrue(driver.findElements(By.cssSelector("a[href*='-shoes/'][href$='.html']")).size() > 0,
                "Shoe listing should contain product detail links");
        assertTrue(driver.getPageSource().toLowerCase().contains("shoes collection"), "Shoe catalog heading should render");
    }

    @Test void productDetailShowsProductNameAndPrice() {
        driver.get(TestConfig.baseUrl() + "/handball-spezial-shoes/IF7087.html");
        wait.until(ExpectedConditions.titleContains("Handball Spezial Shoes"));
        WebElement heading = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("h1")));
        assertTrue(heading.getText().toUpperCase().contains("HANDBALL SPEZIAL"));
        assertTrue(driver.getPageSource().contains("₹"), "Product page should display an INR price");
    }

    @Test void loginRouteLoadsWithoutSubmittingCredentials() {
        driver.get(TestConfig.baseUrl() + "/account-login");
        wait.until(d -> d.getCurrentUrl().contains("account-login"));
        assertTrue(driver.findElements(By.cssSelector("a[href*='account-login']")).size() > 0,
                "Account login route should expose the login navigation");
    }
}
