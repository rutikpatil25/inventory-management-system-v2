package com.example.orderapp.dto;

import java.util.List;

public record CartValidationResponse(boolean valid, List<String> issues, CartResponse cart) {}
