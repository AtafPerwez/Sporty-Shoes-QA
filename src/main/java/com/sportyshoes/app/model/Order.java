package com.sportyshoes.app.model;

import java.time.Instant;
import java.util.List;

public record Order(long id, long userId, List<OrderLine> items, int totalInr, Instant createdAt) {
    public Order { items = List.copyOf(items); }
    public record OrderLine(long productId, String name, int quantity, int unitPriceInr) {}
}
