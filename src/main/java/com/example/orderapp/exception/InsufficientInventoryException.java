package com.example.orderapp.exception;

import java.util.List;

/** Thrown at checkout when requested quantity exceeds available inventory. */
public class InsufficientInventoryException extends RuntimeException {
    private final List<String> issues;

    public InsufficientInventoryException(List<String> issues) {
        super("Insufficient inventory for one or more items");
        this.issues = issues;
    }

    public List<String> getIssues() { return issues; }
}
