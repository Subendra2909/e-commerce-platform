package com.ecommerce.product.service;

import com.ecommerce.product.dto.CreateProductRequest;
import com.ecommerce.product.dto.PagedResponse;
import com.ecommerce.product.dto.ProductResponse;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.UUID;

public interface ProductService {

    PagedResponse<ProductResponse> searchProducts(
            int page,
            int size,
            String sortBy,
            String sortDir,
            UUID categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice
    );
    ProductResponse getProductById(UUID id);
    ProductResponse createProduct(CreateProductRequest request, String role);

}
