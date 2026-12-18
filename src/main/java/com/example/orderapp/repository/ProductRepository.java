package com.example.orderapp.repository;

import com.example.orderapp.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByEnabledTrue();
    List<Product> findByEnabledTrueAndCategoryId(Long categoryId);
    List<Product> findByCategoryId(Long categoryId);
    boolean existsByCategoryId(Long categoryId);
}
