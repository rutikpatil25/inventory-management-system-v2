package com.example.orderapp.service;

import com.example.orderapp.dto.CartItemRequest;
import com.example.orderapp.dto.CartResponse;
import com.example.orderapp.dto.CartValidationResponse;
import com.example.orderapp.entity.Cart;
import com.example.orderapp.entity.CartItem;
import com.example.orderapp.entity.Product;
import com.example.orderapp.entity.User;
import com.example.orderapp.exception.BadRequestException;
import com.example.orderapp.exception.ResourceNotFoundException;
import com.example.orderapp.mapper.DtoMapper;
import com.example.orderapp.repository.CartRepository;
import com.example.orderapp.repository.ProductRepository;
import com.example.orderapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CartResponse getCart(String email) {
        return DtoMapper.toCartResponse(getOrCreateCart(email));
    }

    @Transactional
    public CartResponse addItem(String email, CartItemRequest request) {
        Cart cart = getOrCreateCart(email);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.productId()));
        if (!product.isEnabled()) {
            throw new BadRequestException("Product is not available: " + product.getName());
        }

        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst().orElse(null);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.quantity());
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.quantity());
            cart.getItems().add(item);
        }
        cartRepository.saveAndFlush(cart);
        return DtoMapper.toCartResponse(cart);
    }

    @Transactional
    public CartResponse updateItem(String email, Long itemId, int quantity) {
        Cart cart = getOrCreateCart(email);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + itemId));
        item.setQuantity(quantity);
        cartRepository.saveAndFlush(cart);
        return DtoMapper.toCartResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(String email, Long itemId) {
        Cart cart = getOrCreateCart(email);
        boolean removed = cart.getItems().removeIf(i -> i.getId().equals(itemId));
        if (!removed) {
            throw new ResourceNotFoundException("Cart item not found: " + itemId);
        }
        cartRepository.saveAndFlush(cart);
        return DtoMapper.toCartResponse(cart);
    }

    @Transactional
    public CartResponse clearCart(String email) {
        Cart cart = getOrCreateCart(email);
        cart.getItems().clear();
        cartRepository.saveAndFlush(cart);
        return DtoMapper.toCartResponse(cart);
    }

    /** Dry-run validation: tells the user whether checkout would succeed, without changing anything. */
    @Transactional
    public CartValidationResponse validate(String email) {
        Cart cart = getOrCreateCart(email);
        List<String> issues = new ArrayList<>();
        if (cart.getItems().isEmpty()) {
            issues.add("Cart is empty");
        }
        for (CartItem item : cart.getItems()) {
            Product p = item.getProduct();
            if (!p.isEnabled()) {
                issues.add("Product '" + p.getName() + "' is no longer available");
                continue;
            }
            int stock = p.getInventory() == null ? 0 : p.getInventory().getQuantity();
            if (item.getQuantity() > stock) {
                issues.add(String.format("Insufficient inventory for '%s': requested %d, available %d",
                        p.getName(), item.getQuantity(), stock));
            }
        }
        return new CartValidationResponse(issues.isEmpty(), issues, DtoMapper.toCartResponse(cart));
    }

    private Cart getOrCreateCart(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }
}
