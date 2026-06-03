package com.ecommerce.order.service.impl;

import com.ecommerce.order.client.InventoryClient;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.entity.Order;
import com.ecommerce.common.event.OrderCreatedEvent;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;


    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {

        Order order = Order.builder()
                .id(UUID.randomUUID())
                .userId(request.getUserId())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        orderRepository.save(order);

        // publish event to Kafka
        kafkaTemplate.send("order-created", new OrderCreatedEvent(
                order.getId(),
                order.getProductId(),
                order.getQuantity()
        ));

        return mapToResponse(order);
    }

    public OrderResponse mapToResponse(Order order){
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .productId(order.getProductId())
                .quantity(order.getQuantity())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
//    @Override
//    public OrderResponse createOrder(CreateOrderRequest request) {
//        inventoryClient.decreaseStock(
//                new InventoryClient.DecreaseStockRequest(
//                        request.getProductId(),
//                        request.getQuantity()
//                )
//        );
//
//        // 🔥 SIMULATE FAILURE
//        if (true) {
//            throw new RuntimeException("Simulated failure after stock reduction");
//        }
//        Order order = Order.builder()
//                .id(UUID.randomUUID())
//                .userId(request.getUserId())
//                .productId(request.getProductId())
//                .quantity(request.getQuantity())
//                .status("CREATED")
//                .createdAt(LocalDateTime.now())
//                .build();
//
//        orderRepository.save(order);
//
//        return OrderResponse.builder()
//                .id(order.getId())
//                .userId(order.getUserId())
//                .productId(order.getProductId())
//                .quantity(order.getQuantity())
//                .status(order.getStatus())
//                .createdAt(order.getCreatedAt())
//                .build();
//    }

}
