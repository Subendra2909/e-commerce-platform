package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.DecreaseStockRequest;
import com.ecommerce.inventory.dto.StockResponse;
import com.ecommerce.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    @Value("${server.port}")
    private String port;


    @GetMapping("/{productId}")
    public StockResponse getStock(@PathVariable UUID productId) {
        System.out.println("Served by port: " + port);
        return inventoryService.getStock(productId);
    }

    @PostMapping("/decrease")
    public void decreaseStock(@RequestBody DecreaseStockRequest request) {
        inventoryService.decreaseStock(request);
    }
}
