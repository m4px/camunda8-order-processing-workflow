package com.alvaro.mission.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;

@Component
public class MockInventoryApi {

    private final Map<String, Integer> inventory = new ConcurrentHashMap<>(Map.of(
            "PROD-001", 20,
            "PROD-002", 5));

    public boolean reserve(String productId, int quantity) {
        AtomicBoolean reserved = new AtomicBoolean(false);

        inventory.compute(productId, (id, available) -> {
            if (available == null || quantity <= 0 || available < quantity) {
                return available;
            }

            reserved.set(true);
            return available - quantity;
        });

        return reserved.get();
    }

    public void release(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        inventory.merge(productId, quantity, Integer::sum);
    }
}
