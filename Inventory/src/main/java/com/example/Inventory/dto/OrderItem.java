package com.example.Inventory.dto;
import lombok.Data;

@Data
public class OrderItem {
    private String productId;
    private Integer quantity;
}