package com.example.Order.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
@Data
public class OrderRequest {
    private String customerId;
    private List<OrderItem> items;
    private BigDecimal totalAmount;
}