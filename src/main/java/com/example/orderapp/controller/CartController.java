package com.example.orderapp.controller;

import com.example.orderapp.dto.CartItemRequest;
import com.example.orderapp.dto.CartItemUpdateRequest;
import com.example.orderapp.dto.CartResponse;
import com.example.orderapp.dto.CartValidationResponse;
import com.example.orderapp.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(Principal principal) {
        return cartService.getCart(principal.getName());
    }

    @PostMapping("/items")
    public CartResponse addItem(Principal principal, @Valid @RequestBody CartItemRequest request) {
        return cartService.addItem(principal.getName(), request);
    }

    @PutMapping("/items/{itemId}")
    public CartResponse updateItem(Principal principal, @PathVariable Long itemId,
                                   @Valid @RequestBody CartItemUpdateRequest request) {
        return cartService.updateItem(principal.getName(), itemId, request.quantity());
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(Principal principal, @PathVariable Long itemId) {
        return cartService.removeItem(principal.getName(), itemId);
    }

    @DeleteMapping
    public CartResponse clearCart(Principal principal) {
        return cartService.clearCart(principal.getName());
    }

    /** Dry-run validation of the cart (inventory + availability). Checkout runs the same checks again. */
    @PostMapping("/validate")
    public CartValidationResponse validate(Principal principal) {
        return cartService.validate(principal.getName());
    }
}
