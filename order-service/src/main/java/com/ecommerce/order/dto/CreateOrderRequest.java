package com.ecommerce.order.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class CreateOrderRequest {
    private UUID userId;
    private UUID productId;
    private int quantity;
}
