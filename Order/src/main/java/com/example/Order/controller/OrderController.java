package com.example.Order.controller;


import com.example.Order.dto.OrderRequest;
import com.example.Order.entity.Order;
import com.example.Order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody
                                                           OrderRequest request) {
        Order order = orderService.createOrder(request);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Order created successfully");
        response.put("orderId", order.getOrderId());
        response.put("status", order.getStatus());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "order-service");
        return ResponseEntity.ok(response);
    }
}