package com.omnistock.order.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.omnistock.order.client.InventoryClient;
import com.omnistock.order.client.ProductClient;
import com.omnistock.order.dto.InventoryResponse;
import com.omnistock.order.dto.ProductResponse;
import com.omnistock.order.entity.Order;
import com.omnistock.order.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;

    public OrderService(
            OrderRepository orderRepository,
            ProductClient productClient,
            InventoryClient inventoryClient) {

        this.orderRepository = orderRepository;
        this.productClient = productClient;
        this.inventoryClient = inventoryClient;
    }

    // Create a new order
    public Order createOrder(
            Long productId,
            Integer quantity,
            String warehouseName) {

        // Validate quantity
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        // Validate warehouse
        if (warehouseName == null || warehouseName.isBlank()) {
            throw new IllegalArgumentException(
                    "Warehouse name is required"
            );
        }

        // Get product from Product Service
        ProductResponse product =
                productClient.getProductById(productId);

        if (product == null) {
            throw new RuntimeException(
                    "Product not found: " + productId
            );
        }

        // Check whether product is active
        if (Boolean.FALSE.equals(product.getActive())) {
            throw new IllegalArgumentException(
                    "Product is not active"
            );
        }

        // Get inventory from selected warehouse
        InventoryResponse inventory =
                inventoryClient.getInventoryByProductId(
                        productId,
                        warehouseName
                );

        if (inventory == null) {
            throw new RuntimeException(
                    "Inventory not found for product: "
                    + productId
                    + " in warehouse: "
                    + warehouseName
            );
        }

        // Check available stock
        if (inventory.getQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available: "
                    + inventory.getQuantity()
                    + ", Requested: "
                    + quantity
            );
        }

        // Calculate total amount
        BigDecimal totalAmount =
                product.getPrice()
                       .multiply(BigDecimal.valueOf(quantity));

        // Get logged-in username
        String username =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        // Reduce stock using internal service authentication
        inventoryClient.reduceStock(
                productId,
                warehouseName,
                quantity
        );

        // Create order
        Order order = new Order();

        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setWarehouseName(warehouseName);
        order.setTotalAmount(totalAmount);
        order.setUsername(username);
        order.setStatus("CONFIRMED");

        // Save order
        return orderRepository.save(order);
    }

    // Get all orders
    public List<Order> getAllOrders() {

        return orderRepository.findAll();
    }

    // Get order by ID
    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Order not found: " + id
                        )
                );
    }

    // Get orders by username
    public List<Order> getOrdersByUsername(String username) {

        return orderRepository.findByUsername(username);
    }
}