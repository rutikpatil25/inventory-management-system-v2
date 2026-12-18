package com.example.orderapp.controller;

import com.example.orderapp.dto.CheckoutRequest;
import com.example.orderapp.dto.OrderResponse;
import com.example.orderapp.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(Principal principal, @Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(principal.getName(), request));
    }

    @GetMapping
    public List<OrderResponse> myOrders(Principal principal) {
        return orderService.getMyOrders(principal.getName());
    }

    @GetMapping("/{id}")
    public OrderResponse myOrder(Principal principal, @PathVariable Long id) {
        return orderService.getMyOrder(principal.getName(), id);
    }
}
