
package com.omnistock.order.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.omnistock.order.client.InventoryClient;
import com.omnistock.order.client.ProductClient;
import com.omnistock.order.dto.InventoryResponse;
import com.omnistock.order.dto.ProductResponse;
import com.omnistock.order.entity.Order;
import com.omnistock.order.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductClient productClient;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private OrderService orderService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private ProductResponse createProduct() {
        ProductResponse product = new ProductResponse();
        product.setId(1L);
        product.setName("Laptop");
        product.setPrice(new BigDecimal("50000"));
        product.setActive(true);
        return product;
    }

    private InventoryResponse createInventory(int quantity) {
        InventoryResponse inventory = new InventoryResponse();
        inventory.setProductId(1L);
        inventory.setQuantity(quantity);
        inventory.setWarehouseName("Vijayawada Warehouse");
        return inventory;
    }

    private void loginUser() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(
                "testuser", "password"
            )
        );
    }

    @Test
    void createOrderSuccessfully() {
        loginUser();

        when(productClient.getProductById(1L))
            .thenReturn(createProduct());

        when(inventoryClient.getInventoryByProductId(
            1L, "Vijayawada Warehouse"))
            .thenReturn(createInventory(10));

        when(orderRepository.save(any(Order.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.createOrder(
            1L, 2, "Vijayawada Warehouse"
        );

        assertEquals(1L, result.getProductId());
        assertEquals(2, result.getQuantity());
        assertEquals(new BigDecimal("100000"), result.getTotalAmount());
        assertEquals("testuser", result.getUsername());
        assertEquals("CONFIRMED", result.getStatus());

        verify(inventoryClient).reduceStock(
            1L, "Vijayawada Warehouse", 2
        );
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrderWithInvalidQuantity() {
        assertThrows(IllegalArgumentException.class,
            () -> orderService.createOrder(
                1L, 0, "Vijayawada Warehouse"
            ));

        verifyNoInteractions(productClient, inventoryClient);
    }

    @Test
    void createOrderWithNullQuantity() {
        assertThrows(IllegalArgumentException.class,
            () -> orderService.createOrder(
                1L, null, "Vijayawada Warehouse"
            ));
    }

    @Test
    void createOrderWithInvalidWarehouse() {
        assertThrows(IllegalArgumentException.class,
            () -> orderService.createOrder(1L, 2, " "));

        verifyNoInteractions(productClient, inventoryClient);
    }

    @Test
    void createOrderWhenProductNotFound() {
        when(productClient.getProductById(1L)).thenReturn(null);

        assertThrows(RuntimeException.class,
            () -> orderService.createOrder(
                1L, 2, "Vijayawada Warehouse"
            ));

        verifyNoInteractions(inventoryClient);
    }

    @Test
    void createOrderWhenProductIsInactive() {
        ProductResponse product = createProduct();
        product.setActive(false);

        when(productClient.getProductById(1L)).thenReturn(product);

        assertThrows(IllegalArgumentException.class,
            () -> orderService.createOrder(
                1L, 2, "Vijayawada Warehouse"
            ));

        verifyNoInteractions(inventoryClient);
    }

    @Test
    void createOrderWhenInventoryNotFound() {
        when(productClient.getProductById(1L))
            .thenReturn(createProduct());

        when(inventoryClient.getInventoryByProductId(
            1L, "Vijayawada Warehouse"))
            .thenReturn(null);

        assertThrows(RuntimeException.class,
            () -> orderService.createOrder(
                1L, 2, "Vijayawada Warehouse"
            ));

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrderWhenStockIsInsufficient() {
        when(productClient.getProductById(1L))
            .thenReturn(createProduct());

        when(inventoryClient.getInventoryByProductId(
            1L, "Vijayawada Warehouse"))
            .thenReturn(createInventory(1));

        assertThrows(IllegalArgumentException.class,
            () -> orderService.createOrder(
                1L, 2, "Vijayawada Warehouse"
            ));

        verify(inventoryClient, never()).reduceStock(
            anyLong(), anyString(), anyInt()
        );
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getAllOrdersSuccessfully() {
        when(orderRepository.findAll())
            .thenReturn(List.of(new Order()));

        List<Order> result = orderService.getAllOrders();

        assertEquals(1, result.size());
    }

    @Test
    void getOrderByIdSuccessfully() {
        Order order = new Order();
        order.setId(1L);

        when(orderRepository.findById(1L))
            .thenReturn(Optional.of(order));

        Order result = orderService.getOrderById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void getOrderByIdWhenNotFound() {
        when(orderRepository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
            () -> orderService.getOrderById(99L));
    }

    @Test
    void getOrdersByUsernameSuccessfully() {
        when(orderRepository.findByUsername("testuser"))
            .thenReturn(List.of(new Order()));

        List<Order> result =
            orderService.getOrdersByUsername("testuser");

        assertEquals(1, result.size());
        verify(orderRepository).findByUsername("testuser");
    }
}
