package com.ecommerce.product.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.UUID;

@Data
@AllArgsConstructor
public class StockResponse {
    private UUID productId;
    private int quantity;
}
