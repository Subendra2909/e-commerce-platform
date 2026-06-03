package com.ecommerce.product.service;

import com.ecommerce.product.dto.StockResponse;

import java.util.UUID;

public interface InventoryResilienceService {

    StockResponse getStock(UUID productId);

}
