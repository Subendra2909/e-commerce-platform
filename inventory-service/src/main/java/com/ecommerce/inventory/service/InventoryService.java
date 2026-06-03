package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.DecreaseStockRequest;
import com.ecommerce.inventory.dto.StockResponse;

import java.util.UUID;

public interface InventoryService {

    StockResponse getStock(UUID productId);

    void decreaseStock(DecreaseStockRequest request);
}
