package com.sportyshoes.qa.api;

import com.sportyshoes.qa.config.TestConfig;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/** API contract tests for GET /api/products and GET /api/users (users should expose safe public fields only). */
class StoreApiTest {
    @Test void productsEndpointReturnsProductArray() {
        Response response = given().baseUri(TestConfig.apiBaseUrl()).accept("application/json").when().get("/api/products");
        response.then().statusCode(200).contentType(containsString("application/json"));
        Object body = response.jsonPath().get("");
        org.junit.jupiter.api.Assertions.assertTrue(body instanceof java.util.List, "Expected JSON array of products");
        response.then().body("size()", greaterThan(0)).body("[0]", allOf(hasKey("id"), hasKey("name")));
    }
    @Test void usersEndpointReturnsSafeUserArray() {
        Response response = given().baseUri(TestConfig.apiBaseUrl()).accept("application/json").when().get("/api/users");
        response.then().statusCode(200).contentType(containsString("application/json"));
        Object body = response.jsonPath().get("");
        org.junit.jupiter.api.Assertions.assertTrue(body instanceof java.util.List, "Expected JSON array of registered users");
        if (!response.jsonPath().getList("").isEmpty()) {
            response.then().body("[0]", hasKey("id")).body("[0]", not(hasKey("password")));
        }
    }
}
