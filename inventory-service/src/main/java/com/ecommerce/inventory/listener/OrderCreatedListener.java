package com.ecommerce.inventory.listener;

import com.ecommerce.inventory.dto.DecreaseStockRequest;
import com.ecommerce.inventory.service.InventoryService;
import com.ecommerce.common.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderCreatedListener {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-created", groupId = "inventory-group")
    public void handle(OrderCreatedEvent event) {
        inventoryService.decreaseStock(
                new DecreaseStockRequest(
                        event.productId(),
                        event.quantity()
                )
        );
    }
}