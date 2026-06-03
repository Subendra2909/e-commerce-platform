package com.ecommerce.inventory.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class StockResponse {
    private UUID productId;
    private int quantity;
}
