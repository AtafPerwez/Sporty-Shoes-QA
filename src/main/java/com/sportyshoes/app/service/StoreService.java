package com.sportyshoes.app.service;

import com.sportyshoes.app.model.Order;
import com.sportyshoes.app.model.Product;
import com.sportyshoes.app.model.Shopper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class StoreService {
    private final Map<Long, Product> products = new LinkedHashMap<>();
    private final Map<Long, Account> accounts = new LinkedHashMap<>();
    private final Map<String, Long> userIdByEmail = new HashMap<>();
    private final Map<Long, LinkedHashMap<Long, Integer>> carts = new HashMap<>();
    private final Map<Long, List<Order>> orders = new HashMap<>();
    private final AtomicLong userIds = new AtomicLong(1), orderIds = new AtomicLong(1000);

    public StoreService() { seed(); }

    private void seed() {
        products.put(1L, new Product(1, "Sprint Pro Runner", "Running", 4999, "Lightweight road running shoe."));
        products.put(2L, new Product(2, "Court Classic", "Lifestyle", 3499, "Everyday low-top court shoe."));
        products.put(3L, new Product(3, "Trail Grip X", "Outdoor", 6299, "Durable trail shoe with grippy outsole."));
        register("Demo Shopper", "demo@sporty.test", "DemoPass123!");
    }

    public synchronized List<Product> products() { return List.copyOf(products.values()); }
    public synchronized Optional<Product> product(long id) { return Optional.ofNullable(products.get(id)); }
    public synchronized List<Shopper> users() { return accounts.values().stream().map(Account::shopper).toList(); }

    public synchronized Shopper register(String name, String email, String password) {
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (name == null || name.isBlank() || normalized.isBlank() || password == null || password.length() < 8)
            throw new IllegalArgumentException("Name, email, and password (8+ characters) are required");
        if (userIdByEmail.containsKey(normalized)) throw new IllegalArgumentException("Email is already registered");
        long id = userIds.getAndIncrement();
        Account account = new Account(new Shopper(id, name.trim(), normalized), password);
        accounts.put(id, account); userIdByEmail.put(normalized, id); carts.put(id, new LinkedHashMap<>()); orders.put(id, new ArrayList<>());
        return account.shopper();
    }

    public synchronized Optional<Shopper> login(String email, String password) {
        Long id = userIdByEmail.get(email == null ? "" : email.trim().toLowerCase(Locale.ROOT));
        Account account = id == null ? null : accounts.get(id);
        return account != null && account.password.equals(password) ? Optional.of(account.shopper()) : Optional.empty();
    }

    public synchronized Optional<Shopper> profile(long userId) {
        return Optional.ofNullable(accounts.get(userId)).map(Account::shopper);
    }

    public synchronized Shopper updateProfile(long userId, String name, String email) {
        Account old = accounts.get(userId);
        if (old == null) throw new NoSuchElementException("User not found");
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        Long other = userIdByEmail.get(normalized);
        if (other != null && other != userId) throw new IllegalArgumentException("Email is already registered");
        userIdByEmail.remove(old.shopper.email());
        Shopper updated = new Shopper(userId, name.trim(), normalized);
        accounts.put(userId, new Account(updated, old.password)); userIdByEmail.put(normalized, userId);
        return updated;
    }

    public synchronized List<CartLine> cart(long userId) {
        requireUser(userId);
        return carts.get(userId).entrySet().stream().map(e -> {
            Product p = products.get(e.getKey()); return new CartLine(p, e.getValue());
        }).toList();
    }

    public synchronized List<CartLine> addToCart(long userId, long productId, int quantity) {
        requireUser(userId);
        if (!products.containsKey(productId)) throw new NoSuchElementException("Product not found");
        if (quantity < 1 || quantity > 20) throw new IllegalArgumentException("Quantity must be between 1 and 20");
        carts.get(userId).merge(productId, quantity, Integer::sum);
        return cart(userId);
    }

    public synchronized Order checkout(long userId) {
        List<CartLine> lines = cart(userId);
        if (lines.isEmpty()) throw new IllegalStateException("Cart is empty");
        List<Order.OrderLine> orderLines = lines.stream().map(c -> new Order.OrderLine(c.product.id(), c.product.name(), c.quantity, c.product.priceInr())).toList();
        int total = lines.stream().mapToInt(c -> c.product.priceInr() * c.quantity).sum();
        Order order = new Order(orderIds.getAndIncrement(), userId, orderLines, total, Instant.now());
        orders.get(userId).add(order); carts.get(userId).clear(); return order;
    }

    public synchronized List<Order> orders(long userId) { requireUser(userId); return List.copyOf(orders.get(userId)); }
    private void requireUser(long userId) { if (!accounts.containsKey(userId)) throw new NoSuchElementException("User not found"); }
    private record Account(Shopper shopper, String password) {}
    public record CartLine(Product product, int quantity) {}
}
