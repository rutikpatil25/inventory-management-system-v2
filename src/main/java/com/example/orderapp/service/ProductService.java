package com.example.orderapp.service;

import com.example.orderapp.dto.ProductCreateRequest;
import com.example.orderapp.dto.ProductResponse;
import com.example.orderapp.dto.ProductUpdateRequest;
import com.example.orderapp.entity.Category;
import com.example.orderapp.entity.Inventory;
import com.example.orderapp.entity.Product;
import com.example.orderapp.exception.ResourceNotFoundException;
import com.example.orderapp.mapper.DtoMapper;
import com.example.orderapp.repository.CategoryRepository;
import com.example.orderapp.repository.InventoryRepository;
import com.example.orderapp.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryRepository = inventoryRepository;
    }

    // ---------- Customer view (enabled products only) ----------

    @Transactional(readOnly = true)
    public List<ProductResponse> getActiveProducts(Long categoryId) {
        List<Product> products;
        if (categoryId == null) {
            products = productRepository.findByEnabledTrue();
        } else {
            requireCategory(categoryId);
            products = productRepository.findByEnabledTrueAndCategoryId(categoryId);
        }
        return products.stream().map(DtoMapper::toProductResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getActiveProduct(Long id) {
        Product product = findProduct(id);
        if (!product.isEnabled()) {
            throw new ResourceNotFoundException("Product not found: " + id);
        }
        return DtoMapper.toProductResponse(product);
    }

    // ---------- Admin ----------

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts(Long categoryId) {
        List<Product> products;
        if (categoryId == null) {
            products = productRepository.findAll();
        } else {
            requireCategory(categoryId);
            products = productRepository.findByCategoryId(categoryId);
        }
        return products.stream().map(DtoMapper::toProductResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return DtoMapper.toProductResponse(findProduct(id));
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        Category category = requireCategory(request.categoryId());
        Product product = new Product();
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setEnabled(true);
        product.setCategory(category);

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(request.quantity());
        product.setInventory(inventory);

        return DtoMapper.toProductResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductUpdateRequest request) {
        Product product = findProduct(id);
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(requireCategory(request.categoryId()));
        return DtoMapper.toProductResponse(product);
    }

    @Transactional
    public ProductResponse updatePrice(Long id, BigDecimal price) {
        Product product = findProduct(id);
        product.setPrice(price);
        return DtoMapper.toProductResponse(product);
    }

    @Transactional
    public ProductResponse updateInventory(Long id, int quantity) {
        Product product = findProduct(id);
        Inventory inventory = inventoryRepository.findByProductIdForUpdate(id).orElse(null);
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setProduct(product);
            product.setInventory(inventory);
        }
        inventory.setQuantity(quantity);
        inventoryRepository.save(inventory);
        return DtoMapper.toProductResponse(product);
    }

    @Transactional
    public ProductResponse setEnabled(Long id, boolean enabled) {
        Product product = findProduct(id);
        product.setEnabled(enabled);
        return DtoMapper.toProductResponse(product);
    }

    @Transactional
    public ProductResponse assignCategory(Long id, Long categoryId) {
        Product product = findProduct(id);
        product.setCategory(requireCategory(categoryId));
        return DtoMapper.toProductResponse(product);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    private Category requireCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }
}
