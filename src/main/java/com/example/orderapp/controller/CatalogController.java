package com.example.orderapp.controller;

import com.example.orderapp.dto.CategoryResponse;
import com.example.orderapp.dto.ProductResponse;
import com.example.orderapp.service.CategoryService;
import com.example.orderapp.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Read-only catalog for any logged-in user (shows enabled products only). */
@RestController
@RequestMapping("/api")
public class CatalogController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public CatalogController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return categoryService.getAll();
    }

    @GetMapping("/products")
    public List<ProductResponse> products(@RequestParam(required = false) Long categoryId) {
        return productService.getActiveProducts(categoryId);
    }

    @GetMapping("/products/{id}")
    public ProductResponse product(@PathVariable Long id) {
        return productService.getActiveProduct(id);
    }
}
