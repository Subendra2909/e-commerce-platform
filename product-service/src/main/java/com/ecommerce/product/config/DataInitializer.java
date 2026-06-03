package com.ecommerce.product.config;

import com.ecommerce.product.entity.*;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

@Configuration
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        System.out.println("✅ inside data initialized");
        System.out.println(categoryRepository.count());

        // Prevent duplicate seeding
        if (categoryRepository.count() > 2) {
            return;
        }

        // 1️⃣ Create categories
        List<Category> categories = List.of(
                Category.builder().name("Electronics").build(),
                Category.builder().name("Books").build(),
                Category.builder().name("Clothing").build(),
                Category.builder().name("Home").build(),
                Category.builder().name("Sports").build()
        );

        categoryRepository.saveAll(categories);

        // 2️⃣ Create products
        Random random = new Random();

        for (int i = 1; i <= 30; i++) {

            Category category = categories.get(random.nextInt(categories.size()));

            Product product = Product.builder()
                    .name("Product " + i)
                    .description("Sample description for product " + i)
                    .price(BigDecimal.valueOf(50 + random.nextInt(500)))
                    .status(ProductStatus.ACTIVE)
                    .category(category)
                    .build();

            productRepository.save(product);
        }

        System.out.println("✅ Sample data initialized");
    }
}
