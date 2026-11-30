package com.sportyshoes.qa.api;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import com.sportyshoes.app.SportyShoesApplication;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(classes = SportyShoesApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StoreApiTest {
    @LocalServerPort int port;
    @BeforeEach void configurePort() { RestAssured.port = port; }

    @Test void productsEndpointReturnsProductArray() {
        given().accept("application/json").when().get("/api/products")
                .then().statusCode(200).contentType(containsString("application/json"))
                .body("size()", greaterThanOrEqualTo(3)).body("[0]", allOf(hasKey("id"), hasKey("name"), hasKey("priceInr")));
    }

    @Test void usersEndpointReturnsSafeUserArray() {
        given().accept("application/json").when().get("/api/users")
                .then().statusCode(200).contentType(containsString("application/json"))
                .body("size()", greaterThanOrEqualTo(1)).body("[0]", hasKey("id"))
                .body("[0]", hasKey("email")).body("[0]", not(hasKey("password")));
    }

    @Test void userCanRegisterLoginAndReadProfile() {
        String email = "api-" + java.util.UUID.randomUUID() + "@example.test";
        Integer id = given().contentType("application/json").body(java.util.Map.of("name", "API Runner", "email", email, "password", "TestPass123!"))
                .when().post("/api/users").then().statusCode(200).body("email", equalTo(email)).extract().path("id");
        given().contentType("application/json").body(java.util.Map.of("email", email, "password", "TestPass123!"))
                .when().post("/api/login").then().statusCode(200).body("id", equalTo(id));
        given().when().get("/api/profile/{id}", id).then().statusCode(200).body("name", equalTo("API Runner"));
    }
}
