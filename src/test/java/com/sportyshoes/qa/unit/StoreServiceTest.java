package com.sportyshoes.qa.unit;

import com.sportyshoes.app.service.StoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StoreServiceTest {
    private StoreService store;
    @BeforeEach void setUp() { store = new StoreService(); }

    @Test void seedsProductsAndDemoAccountWithoutExposingPassword() {
        assertEquals(3, store.products().size());
        assertTrue(store.users().stream().anyMatch(u -> u.email().equals("demo@sporty.test")));
        assertFalse(store.users().get(0).toString().contains("DemoPass123!"));
    }

    @Test void registerRejectsDuplicateEmailAndInvalidPassword() {
        assertThrows(IllegalArgumentException.class, () -> store.register("Dup", "demo@sporty.test", "password123"));
        assertThrows(IllegalArgumentException.class, () -> store.register("Short", "short@example.test", "123"));
    }

    @Test void loginRejectsWrongPasswordAndAcceptsCorrectPassword() {
        assertTrue(store.login("demo@sporty.test", "wrong-password").isEmpty());
        assertTrue(store.login(" DEMO@sporty.test ", "DemoPass123!").isPresent());
    }

    @Test void checkoutCreatesOrderAndEmptiesCart() {
        long userId = store.login("demo@sporty.test", "DemoPass123!").orElseThrow().id();
        store.addToCart(userId, 1, 2);
        var order = store.checkout(userId);
        assertEquals(9998, order.totalInr());
        assertEquals(1, store.orders(userId).size());
        assertTrue(store.cart(userId).isEmpty());
    }

    @Test void emptyCartCannotBeCheckedOut() {
        long userId = store.login("demo@sporty.test", "DemoPass123!").orElseThrow().id();
        assertThrows(IllegalStateException.class, () -> store.checkout(userId));
    }
}
