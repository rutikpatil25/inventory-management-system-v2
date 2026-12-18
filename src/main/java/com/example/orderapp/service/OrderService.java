package com.example.orderapp.service;

import com.example.orderapp.dto.CheckoutRequest;
import com.example.orderapp.dto.OrderResponse;
import com.example.orderapp.entity.*;
import com.example.orderapp.exception.BadRequestException;
import com.example.orderapp.exception.CartValidationException;
import com.example.orderapp.exception.InsufficientInventoryException;
import com.example.orderapp.exception.ResourceNotFoundException;
import com.example.orderapp.mapper.DtoMapper;
import com.example.orderapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OrderService {

    private static final Set<String> PAYMENT_METHODS = Set.of("COD", "CARD", "UPI");

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final InventoryRepository inventoryRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                        AddressRepository addressRepository, UserRepository userRepository,
                        InventoryRepository inventoryRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.inventoryRepository = inventoryRepository;
    }

    /**
     * Checkout flow (single transaction - any failure rolls everything back):
     *  1. Load user, cart and the user's own address
     *  2. Validate the cart (not empty, products enabled)           -> CartValidationException
     *  3. Lock inventory rows and validate stock                    -> InsufficientInventoryException
     *  4. (Simulated) payment - only reached after validation passes
     *  5. Create order + order items (price snapshot)
     *  6. Reduce inventory and clear the cart
     */
    @Transactional
    public OrderResponse checkout(String email, CheckoutRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String paymentMethod = request.paymentMethod().trim().toUpperCase();
        if (!PAYMENT_METHODS.contains(paymentMethod)) {
            throw new BadRequestException("Unsupported payment method. Allowed: " + PAYMENT_METHODS);
        }

        Address address = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found: " + request.addressId()));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CartValidationException(List.of("Cart is empty")));
        if (cart.getItems().isEmpty()) {
            throw new CartValidationException(List.of("Cart is empty"));
        }

        // Sort by product id so concurrent checkouts always lock rows in the same order (avoids deadlocks)
        List<CartItem> items = new ArrayList<>(cart.getItems());
        items.sort(Comparator.comparing(i -> i.getProduct().getId()));

        // Step 2: cart validation (mandatory before payment)
        List<String> cartIssues = new ArrayList<>();
        for (CartItem item : items) {
            if (!item.getProduct().isEnabled()) {
                cartIssues.add("Product '" + item.getProduct().getName() + "' is no longer available");
            }
        }
        if (!cartIssues.isEmpty()) {
            throw new CartValidationException(cartIssues);
        }

        // Step 3: lock inventory rows + check stock
        Map<Long, Inventory> locked = new LinkedHashMap<>();
        List<String> stockIssues = new ArrayList<>();
        for (CartItem item : items) {
            Product p = item.getProduct();
            Inventory inventory = inventoryRepository.findByProductIdForUpdate(p.getId()).orElse(null);
            int available = inventory == null ? 0 : inventory.getQuantity();
            if (item.getQuantity() > available) {
                stockIssues.add(String.format("Insufficient inventory for '%s': requested %d, available %d",
                        p.getName(), item.getQuantity(), available));
            } else {
                locked.put(p.getId(), inventory);
            }
        }
        if (!stockIssues.isEmpty()) {
            throw new InsufficientInventoryException(stockIssues);
        }

        // Step 4: payment (simulated). COD is paid on delivery, others are treated as paid.
        String paymentStatus = "COD".equals(paymentMethod) ? "PENDING" : "PAID";

        // Step 5 + 6: build order, reduce inventory
        CustomerOrder order = new CustomerOrder();
        order.setUser(user);
        order.setAddress(address);
        order.setStatus(OrderStatus.PLACED);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus(paymentStatus);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            Product p = item.getProduct();
            BigDecimal lineTotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(p);
            orderItem.setProductName(p.getName());
            orderItem.setUnitPrice(p.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setLineTotal(lineTotal);
            order.getItems().add(orderItem);
            total = total.add(lineTotal);

            Inventory inventory = locked.get(p.getId());
            inventory.setQuantity(inventory.getQuantity() - item.getQuantity());
        }
        order.setTotalAmount(total);

        CustomerOrder saved = orderRepository.saveAndFlush(order);
        cart.getItems().clear();   // cart is emptied after a successful order
        return DtoMapper.toOrderResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(DtoMapper::toOrderResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(String email, Long orderId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        CustomerOrder order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return DtoMapper.toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(DtoMapper::toOrderResponse).toList();
    }
}
