package com.ecommerce.order.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class OrderResponse {
    private UUID id;
    private UUID userId;
    private UUID productId;
    private int quantity;
    private String status;
    private LocalDateTime createdAt;
}
