package com.app.EcommerceSOA.dto;

import lombok.Data;

@Data
public class ProductRequest {
    private String name;
    private String description;
    private Double price;
    private Long categoryId; // Just the ID, not the whole object
    private String imageUrl;
    private Long sellerId;
}
