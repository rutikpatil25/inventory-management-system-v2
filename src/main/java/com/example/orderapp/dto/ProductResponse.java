package com.example.orderapp.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, String description, BigDecimal price,
                              boolean enabled, Long categoryId, String categoryName, int stock) {}
