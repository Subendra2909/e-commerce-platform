package com.ecommerce.inventory.service.impl;

import com.ecommerce.inventory.dto.DecreaseStockRequest;
import com.ecommerce.inventory.dto.StockResponse;
import com.ecommerce.inventory.entity.Stock;
import com.ecommerce.inventory.repository.StockRepository;
import com.ecommerce.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final StockRepository stockRepository;

    @Override
    public StockResponse getStock(UUID productId) {

        Stock stock = stockRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        return StockResponse.builder()
                .productId(stock.getProductId())
                .quantity(stock.getQuantity())
                .build();
    }

    @Override
    public void decreaseStock(DecreaseStockRequest request) {

        Stock stock = stockRepository.findByProductId(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        if (stock.getQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        stock.setQuantity(stock.getQuantity() - request.getQuantity());
        stock.setUpdatedAt(LocalDateTime.now());

        stockRepository.save(stock);
    }
}
