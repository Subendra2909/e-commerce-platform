package com.ecommerce.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class DecreaseStockRequest {
    private UUID productId;
    private int quantity;
}
