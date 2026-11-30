package com.sportyshoes.app.web;

import com.sportyshoes.app.model.Order;
import com.sportyshoes.app.model.Product;
import com.sportyshoes.app.model.Shopper;
import com.sportyshoes.app.service.StoreService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StoreController {
    private final StoreService store;
    public StoreController(StoreService store) { this.store = store; }

    @GetMapping("/products") public List<Product> products() { return store.products(); }
    @GetMapping("/products/{id}") public Product product(@PathVariable long id) { return store.product(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    @GetMapping("/users") public List<Shopper> users() { return store.users(); }

    @PostMapping("/users") public Shopper register(@RequestBody RegisterRequest request) {
        try { return store.register(request.name(), request.email(), request.password()); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
    @PostMapping("/login") public Shopper login(@RequestBody LoginRequest request) {
        return store.login(request.email(), request.password()).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect"));
    }
    @GetMapping("/profile/{userId}") public Shopper profile(@PathVariable long userId) {
        return store.profile(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @PutMapping("/profile/{userId}") public Shopper updateProfile(@PathVariable long userId, @RequestBody ProfileRequest request) {
        try { return store.updateProfile(userId, request.name(), request.email()); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
        catch (java.util.NoSuchElementException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()); }
    }
    @GetMapping("/cart/{userId}") public List<StoreService.CartLine> cart(@PathVariable long userId) {
        try { return store.cart(userId); } catch (java.util.NoSuchElementException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND); }
    }
    @PostMapping("/cart/{userId}/items") public List<StoreService.CartLine> addItem(@PathVariable long userId, @RequestBody CartRequest request) {
        try { return store.addToCart(userId, request.productId(), request.quantity()); }
        catch (IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
        catch (java.util.NoSuchElementException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()); }
    }
    @PostMapping("/checkout/{userId}") public Order checkout(@PathVariable long userId) {
        try { return store.checkout(userId); }
        catch (IllegalStateException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
        catch (java.util.NoSuchElementException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND); }
    }
    @GetMapping("/orders/{userId}") public List<Order> orders(@PathVariable long userId) {
        try { return store.orders(userId); } catch (java.util.NoSuchElementException e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND); }
    }

    public record RegisterRequest(String name, String email, String password) {}
    public record LoginRequest(String email, String password) {}
    public record ProfileRequest(String name, String email) {}
    public record CartRequest(long productId, int quantity) {}
}
