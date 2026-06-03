package com.ecommerce.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(name = "inventory-service")
public interface InventoryClient {

    @PostMapping("/inventory/decrease")
    void decreaseStock(DecreaseStockRequest request);

    record DecreaseStockRequest(UUID productId, int quantity) {}
}
