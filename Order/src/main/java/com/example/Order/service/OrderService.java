package com.example.Order.service;


import com.example.Order.dto.OrderEvent;
import com.example.Order.dto.OrderRequest;
import com.example.Order.entity.Order;
import com.example.Order.repository.OrderRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;
    @Transactional
    public Order createOrder(OrderRequest request) {
        try {
// Generate order ID
            String orderId = "ORD-" + UUID.randomUUID().toString().substring(0,
                    8).toUpperCase();
// Create order entity
            Order order = new Order();
            order.setOrderId(orderId);
            order.setCustomerId(request.getCustomerId());
            order.setItems(objectMapper.writeValueAsString(request.getItems()));
            order.setTotalAmount(request.getTotalAmount());
            order.setStatus("PENDING");
            order.setCreatedAt(LocalDateTime.now());
// Save to database
            Order savedOrder = orderRepository.save(order);
            log.info("Order saved to database: {}", orderId);
// Publish to Kafka
            OrderEvent event = new OrderEvent(
                    orderId,
                    request.getCustomerId(),
                    request.getItems(),
                    request.getTotalAmount(),
                    "PENDING",
                    LocalDateTime.now()
            );
            kafkaTemplate.send("orders", orderId, event);
            log.info("Order published to Kafka: {}", orderId);
            return savedOrder;
        } catch (Exception e) {
            log.error("Error creating order", e);
            throw new RuntimeException("Failed to create order", e);
        }
    }
}