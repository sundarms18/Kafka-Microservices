package com.example.Inventory.config;

import com.example.Inventory.entity.Product;
import com.example.Inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            productRepository.save(new Product(null, "PROD-1", "Laptop", 10));
            productRepository.save(new Product(null, "PROD-2", "Mouse", 50));
            productRepository.save(new Product(null, "PROD-3", "Keyboard", 30));
            log.info("Initial inventory data loaded");
        }
    }
}
