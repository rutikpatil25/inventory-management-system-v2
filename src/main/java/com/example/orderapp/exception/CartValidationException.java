package com.example.orderapp.exception;

import java.util.List;

/** Thrown when the cart is empty or contains unavailable products. */
public class CartValidationException extends RuntimeException {
    private final List<String> issues;

    public CartValidationException(List<String> issues) {
        super("Cart validation failed");
        this.issues = issues;
    }

    public List<String> getIssues() { return issues; }
}
