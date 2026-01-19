package com.example.InventoryService.dto;

import lombok.Data;

@Data
public class OrderItem {
    private String productId;
    private Integer quantity;
}
