package com.example.orderapp.service;

import com.example.orderapp.dto.CategoryRequest;
import com.example.orderapp.dto.CategoryResponse;
import com.example.orderapp.entity.Category;
import com.example.orderapp.exception.BadRequestException;
import com.example.orderapp.exception.DuplicateResourceException;
import com.example.orderapp.exception.ResourceNotFoundException;
import com.example.orderapp.mapper.DtoMapper;
import com.example.orderapp.repository.CategoryRepository;
import com.example.orderapp.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(DtoMapper::toCategoryResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category already exists: " + name);
        }
        Category category = new Category();
        category.setName(name);
        category.setDescription(request.description());
        return DtoMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = find(id);
        String name = request.name().trim();
        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category already exists: " + name);
        }
        category.setName(name);
        category.setDescription(request.description());
        return DtoMapper.toCategoryResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = find(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new BadRequestException("Cannot delete category that still has products. Reassign the products first.");
        }
        categoryRepository.delete(category);
    }

    private Category find(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }
}
