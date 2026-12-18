package com.example.orderapp.config;

import com.example.orderapp.entity.*;
import com.example.orderapp.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Seeds roles, default accounts and a little demo catalog on first start. */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository,
                      CategoryRepository categoryRepository, ProductRepository productRepository,
                      PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        for (RoleName name : RoleName.values()) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(new Role(name));
            }
        }

        createUser("Super Admin", "superadmin@example.com", "Admin@123", RoleName.SUPER_ADMIN);
        createUser("Admin", "admin@example.com", "Admin@123", RoleName.ADMIN);
        createUser("Demo User", "user@example.com", "User@123", RoleName.USER);

        if (categoryRepository.count() == 0) {
            Category electronics = createCategory("Electronics", "Phones, laptops and accessories");
            Category books = createCategory("Books", "Technical and fiction books");
            createProduct("Wireless Mouse", "2.4GHz wireless mouse", "799.00", electronics, 25);
            createProduct("Mechanical Keyboard", "Blue switch keyboard", "3499.00", electronics, 10);
            createProduct("Clean Code", "A Handbook of Agile Software Craftsmanship", "1299.00", books, 5);
            createProduct("Effective Java", "Best practices for the Java platform", "1599.00", books, 3);
        }
        log.info("Seed data ready. Accounts: superadmin@example.com / admin@example.com (Admin@123), user@example.com (User@123)");
    }

    private void createUser(String name, String email, String rawPassword, RoleName roleName) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(roleRepository.findByName(roleName).orElseThrow());
        userRepository.save(user);
    }

    private Category createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private void createProduct(String name, String description, String price, Category category, int quantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setEnabled(true);
        product.setCategory(category);

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(quantity);
        product.setInventory(inventory);

        productRepository.save(product);
    }
}
