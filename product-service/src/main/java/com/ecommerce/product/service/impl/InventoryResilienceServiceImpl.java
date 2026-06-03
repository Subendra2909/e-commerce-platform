package com.ecommerce.product.service.impl;

import com.ecommerce.product.client.InventoryClient;
import com.ecommerce.product.dto.StockResponse;
import com.ecommerce.product.service.InventoryResilienceService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryResilienceServiceImpl implements InventoryResilienceService {

    private final InventoryClient inventoryClient;

    @Override
    @CircuitBreaker(name = "inventoryService", fallbackMethod = "fallbackStock")
    public StockResponse getStock(UUID productId) {
        return inventoryClient.getStock(productId);
    }

    public StockResponse fallbackStock(UUID productId, Throwable ex) {
        return new StockResponse(productId, 0);
    }
}
