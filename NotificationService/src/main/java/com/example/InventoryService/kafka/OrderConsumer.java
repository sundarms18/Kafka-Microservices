package com.example.InventoryService.kafka;

import com.example.InventoryService.dto.OrderEvent;
import com.example.InventoryService.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "orders", groupId = "notification-service-group")
    public void consumeOrder(OrderEvent orderEvent) {
        try {
            log.info("Received order event: {}", orderEvent.getOrderId());
            notificationService.processOrderNotification(orderEvent);
        } catch (Exception e) {
            log.error("Error processing order event", e);
        }
    }
}