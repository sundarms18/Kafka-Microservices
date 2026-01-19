package com.example.Inventory.kafka;

import com.example.Inventory.dto.OrderEvent;
import com.example.Inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderConsumer {
    private final InventoryService inventoryService;

    @KafkaListener(topics = "orders", groupId = "inventory-service-group")
    public void consumeOrder(OrderEvent orderEvent) {
        try {
            log.info("Received order event: {}", orderEvent.getOrderId());
            inventoryService.processOrder(orderEvent);
        } catch (Exception e) {
            log.error("Error processing order event", e);
        }
    }
}
