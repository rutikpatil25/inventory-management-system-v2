package com.example.orderapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CheckoutRequest(
        @NotNull(message = "Address id is required") Long addressId,
        @NotBlank(message = "Payment method is required (COD, CARD or UPI)") String paymentMethod
) {}
