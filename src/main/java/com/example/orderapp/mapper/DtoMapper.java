package com.example.orderapp.mapper;

import com.example.orderapp.dto.*;
import com.example.orderapp.entity.*;

import java.math.BigDecimal;
import java.util.List;

/** Entity -> DTO conversion. Call inside a transaction (some associations are lazy). */
public final class DtoMapper {

    private DtoMapper() {}

    public static UserResponse toUserResponse(User u) {
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole().getName().name(), u.isEnabled());
    }

    public static CategoryResponse toCategoryResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
    }

    public static ProductResponse toProductResponse(Product p) {
        Category c = p.getCategory();
        int stock = p.getInventory() == null ? 0 : p.getInventory().getQuantity();
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.isEnabled(),
                c == null ? null : c.getId(), c == null ? null : c.getName(), stock);
    }

    public static CartResponse toCartResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(i -> {
            Product p = i.getProduct();
            BigDecimal line = p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
            return new CartItemResponse(i.getId(), p.getId(), p.getName(), p.getPrice(), i.getQuantity(), line);
        }).toList();
        BigDecimal total = items.stream().map(CartItemResponse::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(cart.getId(), items, total);
    }

    public static AddressResponse toAddressResponse(Address a) {
        return new AddressResponse(a.getId(), a.getFullName(), a.getPhone(), a.getAddressLine1(), a.getAddressLine2(),
                a.getCity(), a.getState(), a.getPostalCode(), a.getCountry());
    }

    public static OrderResponse toOrderResponse(CustomerOrder o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(i.getProduct().getId(), i.getProductName(), i.getUnitPrice(),
                        i.getQuantity(), i.getLineTotal()))
                .toList();
        return new OrderResponse(o.getId(), o.getUser().getId(), o.getUser().getEmail(), o.getStatus().name(),
                o.getPaymentMethod(), o.getPaymentStatus(), o.getTotalAmount(), o.getCreatedAt(),
                toAddressResponse(o.getAddress()), items);
    }
}
