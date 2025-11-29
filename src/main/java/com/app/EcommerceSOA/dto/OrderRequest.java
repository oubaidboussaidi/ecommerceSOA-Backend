package com.app.EcommerceSOA.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {
    private String street;
    private String city;
    private String zipCode;
    private String country;
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;
    }
}
