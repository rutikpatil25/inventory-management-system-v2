package com.example.orderapp.controller;

import com.example.orderapp.dto.*;
import com.example.orderapp.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** ADMIN and SUPER_ADMIN: product, price, inventory, status and category assignment. */
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> all(@RequestParam(required = false) Long categoryId) {
        return productService.getAllProducts(categoryId);
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return productService.getProduct(id);
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductUpdateRequest request) {
        return productService.update(id, request);
    }

    @PatchMapping("/{id}/price")
    public ProductResponse updatePrice(@PathVariable Long id, @Valid @RequestBody PriceUpdateRequest request) {
        return productService.updatePrice(id, request.price());
    }

    @PatchMapping("/{id}/inventory")
    public ProductResponse updateInventory(@PathVariable Long id, @Valid @RequestBody InventoryUpdateRequest request) {
        return productService.updateInventory(id, request.quantity());
    }

    @PatchMapping("/{id}/status")
    public ProductResponse setStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        return productService.setEnabled(id, enabled);
    }

    @PatchMapping("/{id}/category/{categoryId}")
    public ProductResponse assignCategory(@PathVariable Long id, @PathVariable Long categoryId) {
        return productService.assignCategory(id, categoryId);
    }
}
