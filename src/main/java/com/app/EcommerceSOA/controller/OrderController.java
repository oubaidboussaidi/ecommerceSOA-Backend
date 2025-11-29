package com.app.EcommerceSOA.controller;

import com.app.EcommerceSOA.dto.OrderRequest;
import com.app.EcommerceSOA.model.Order;
import com.app.EcommerceSOA.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestBody OrderRequest request,
            @RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(orderService.createOrder(request, token));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<Order>> getMyOrders(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(orderService.getMyOrders(token));
    }
}
