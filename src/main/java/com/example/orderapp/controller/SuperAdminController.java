package com.example.orderapp.controller;

import com.example.orderapp.dto.*;
import com.example.orderapp.service.CategoryService;
import com.example.orderapp.service.OrderService;
import com.example.orderapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/** SUPER_ADMIN only: users & roles, categories, all orders. */
@RestController
@RequestMapping("/api/super-admin")
public class SuperAdminController {

    private final UserService userService;
    private final CategoryService categoryService;
    private final OrderService orderService;

    public SuperAdminController(UserService userService, CategoryService categoryService, OrderService orderService) {
        this.userService = userService;
        this.categoryService = categoryService;
        this.orderService = orderService;
    }

    // ----- users & roles -----

    @GetMapping("/users")
    public List<UserResponse> users() {
        return userService.getAllUsers();
    }

    @GetMapping("/users/{id}")
    public UserResponse user(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PatchMapping("/users/{id}/role")
    public UserResponse changeRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request,
                                   Principal principal) {
        return userService.changeRole(id, request.role(), principal.getName());
    }

    @PatchMapping("/users/{id}/status")
    public UserResponse setStatus(@PathVariable Long id, @RequestParam boolean enabled, Principal principal) {
        return userService.setEnabled(id, enabled, principal.getName());
    }

    // ----- categories -----

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    @PutMapping("/categories/{id}")
    public CategoryResponse updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return categoryService.update(id, request);
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ----- orders -----

    @GetMapping("/orders")
    public List<OrderResponse> allOrders() {
        return orderService.getAllOrders();
    }
}
