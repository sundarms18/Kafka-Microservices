package com.example.Inventory.service;

import com.example.Inventory.dto.OrderEvent;
import com.example.Inventory.dto.OrderItem;
import com.example.Inventory.entity.Product;
import com.example.Inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {
    private final ProductRepository productRepository;

    @Transactional
    public void processOrder(OrderEvent orderEvent) {
        log.info("\n=== Inventory Service: Processing Order ===");
        log.info("Order ID: {}", orderEvent.getOrderId());
        log.info("Customer ID: {}", orderEvent.getCustomerId());

        boolean allItemsAvailable = true;
        StringBuilder resultLog = new StringBuilder();

        for (OrderItem item : orderEvent.getItems()) {
            Product product = productRepository.findByProductId(item.getProductId())
                    .orElse(null);

            if (product == null) {
                log.warn("Product {} not found in inventory", item.getProductId());
                allItemsAvailable = false;
                break;
            }

            if (product.getStock() >= item.getQuantity()) {
                // Update stock
                int newStock = product.getStock() - item.getQuantity();
                product.setStock(newStock);
                productRepository.save(product);

                String logEntry = String.format("✓ Reserved %d x %s (Stock: %d)",
                        item.getQuantity(), product.getName(), newStock);
                log.info(logEntry);
                resultLog.append(logEntry).append("\n");
            } else {
                String logEntry = String.format("✗ Insufficient stock for %s. Available: %d, Requested: %d",
                product.getName(), product.getStock(), item.getQuantity());
                log.warn(logEntry);
                allItemsAvailable = false;
                break;
            }
        }

        if (allItemsAvailable) {
            log.info("Inventory Service: Order processed successfully");
        } else {
            log.warn("Inventory Service: Order rejected - insufficient stock");
        }
        log.info("==========================================\n");
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}