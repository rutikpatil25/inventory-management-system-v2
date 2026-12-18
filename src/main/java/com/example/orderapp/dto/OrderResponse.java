package com.example.orderapp.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, Long userId, String userEmail, String status, String paymentMethod,
                            String paymentStatus, BigDecimal totalAmount, LocalDateTime createdAt,
                            AddressResponse shippingAddress, List<OrderItemResponse> items) {}
