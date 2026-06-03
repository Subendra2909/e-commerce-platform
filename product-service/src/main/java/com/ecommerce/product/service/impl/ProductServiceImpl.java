package com.ecommerce.product.service.impl;

import com.ecommerce.product.client.InventoryClient;
import com.ecommerce.product.dto.CreateProductRequest;
import com.ecommerce.product.dto.PagedResponse;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.dto.StockResponse;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.entity.ProductStatus;
import com.ecommerce.product.exception.ForbiddenException;
import com.ecommerce.product.exception.NotFoundException;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.service.InventoryResilienceService;
import com.ecommerce.product.service.ProductService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryClient inventoryClient;
    private final InventoryResilienceService inventoryResilienceService;


    @Override
    @Cacheable(value = "products_v1",
            key = "#page + '-' + #size + '-' + #sortBy + '-' + #sortDir + '-' + #categoryId + '-' + #minPrice + '-' + #maxPrice")
    public PagedResponse<ProductResponse> searchProducts(
            int page,
            int size,
            String sortBy,
            String sortDir,
            UUID categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage;

        if (categoryId != null && minPrice != null && maxPrice != null) {
            productPage = productRepository
                    .findByStatusAndCategory_IdAndPriceBetween(
                            ProductStatus.ACTIVE,
                            categoryId,
                            minPrice,
                            maxPrice,
                            pageable
                    );
        } else {
            productPage = productRepository
                    .findByStatus(ProductStatus.ACTIVE, pageable);
        }

        Page<ProductResponse> dtoPage = productPage.map(this::mapToDto);

        return PagedResponse.<ProductResponse>builder()
                .content(dtoPage.getContent())
                .page(dtoPage.getNumber())
                .size(dtoPage.getSize())
                .totalElements(dtoPage.getTotalElements())
                .totalPages(dtoPage.getTotalPages())
                .last(dtoPage.isLast())
                .build();
    }


    @Override
    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));

        return mapToDto(product);
    }

    @Override
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse createProduct(CreateProductRequest request, String role) {

        if (!"ADMIN".equals(role)) {
            throw new ForbiddenException("Only ADMIN can perform this action");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Product not found"));

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .status(ProductStatus.ACTIVE)
                .category(category)
                .build();

        productRepository.save(product);

        return mapToDto(product);
    }

    private ProductResponse mapToDto(Product product) {
        StockResponse stock = inventoryResilienceService.getStock(product.getId());
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .categoryName(product.getCategory().getName())
                .quantity(stock.getQuantity())
                .build();
    }

//    @CircuitBreaker(name = "inventoryService", fallbackMethod = "fallbackStock")
//    public StockResponse getStockWithResilience(UUID productId) {
//        return inventoryClient.getStock(productId);
//    }
//
//    public StockResponse fallbackStock(UUID productId, Throwable ex) {
//        return new StockResponse(productId, 0);
//    }

}
