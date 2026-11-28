
package com.omnistock.order.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.omnistock.order.entity.Order;
import com.omnistock.order.service.OrderService;
import com.omnistock.order.security.JwtTokenProvider;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    private Order createOrder() {

        Order order = new Order(
            1L,
            2,
            "Vijayawada Warehouse",
            new BigDecimal("100000"),
            "testuser",
            "CONFIRMED"
        );

        order.setId(1L);

        return order;
    }

    @Test
    void createOrderSuccessfully() throws Exception {

        when(orderService.createOrder(
            1L, 2, "Vijayawada Warehouse"
        )).thenReturn(createOrder());

        mockMvc.perform(post("/api/orders")
                .param("productId", "1")
                .param("quantity", "2")
                .param("warehouseName", "Vijayawada Warehouse"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.productId").value(1))
            .andExpect(jsonPath("$.quantity").value(2))
            .andExpect(jsonPath("$.username").value("testuser"))
            .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void createOrderWithDefaultWarehouse() throws Exception {

        when(orderService.createOrder(
            1L, 2, "Vijayawada Warehouse"
        )).thenReturn(createOrder());

        mockMvc.perform(post("/api/orders")
                .param("productId", "1")
                .param("quantity", "2"))
            .andExpect(status().isOk());

        verify(orderService).createOrder(
            1L, 2, "Vijayawada Warehouse"
        );
    }

    @Test
    void getAllOrdersSuccessfully() throws Exception {

        when(orderService.getAllOrders())
            .thenReturn(List.of(createOrder()));

        mockMvc.perform(get("/api/orders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].productId").value(1))
            .andExpect(jsonPath("$[0].quantity").value(2));
    }

    @Test
    void getAllOrdersWhenEmpty() throws Exception {

        when(orderService.getAllOrders())
            .thenReturn(List.of());

        mockMvc.perform(get("/api/orders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void getOrderByIdSuccessfully() throws Exception {

        when(orderService.getOrderById(1L))
            .thenReturn(createOrder());

        mockMvc.perform(get("/api/orders/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.productId").value(1))
            .andExpect(jsonPath("$.totalAmount").value(100000))
            .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
