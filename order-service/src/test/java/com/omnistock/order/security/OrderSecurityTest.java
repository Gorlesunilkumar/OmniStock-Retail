
package com.omnistock.order.security;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.List;

import io.jsonwebtoken.Claims;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.omnistock.order.controller.OrderController;
import com.omnistock.order.entity.Order;
import com.omnistock.order.service.OrderService;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class OrderSecurityTest {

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

    private void mockJwt(String token, String role) {
        Claims claims = mock(Claims.class);

        when(jwtTokenProvider.validateToken(token))
            .thenReturn(claims);

        when(claims.getSubject())
            .thenReturn("testuser");

        when(claims.get("role", String.class))
            .thenReturn(role);
    }

    @Test
    void accessWithoutTokenDenied() throws Exception {

        mockMvc.perform(get("/api/orders"))
            .andExpect(status().isForbidden());
    }

    @Test
    void userCanGetAllOrders() throws Exception {

        mockJwt("user-token", "USER");

        when(orderService.getAllOrders())
            .thenReturn(List.of(createOrder()));

        mockMvc.perform(get("/api/orders")
                .header("Authorization", "Bearer user-token"))
            .andExpect(status().isOk());
    }

    @Test
    void managerCanGetAllOrders() throws Exception {

        mockJwt("manager-token", "MANAGER");

        when(orderService.getAllOrders())
            .thenReturn(List.of(createOrder()));

        mockMvc.perform(get("/api/orders")
                .header("Authorization", "Bearer manager-token"))
            .andExpect(status().isOk());
    }

    @Test
    void userCanCreateOrder() throws Exception {

        mockJwt("user-token", "USER");

        when(orderService.createOrder(
            1L, 2, "Vijayawada Warehouse"))
            .thenReturn(createOrder());

        mockMvc.perform(post("/api/orders")
                .header("Authorization", "Bearer user-token")
                .param("productId", "1")
                .param("quantity", "2")
                .param("warehouseName", "Vijayawada Warehouse"))
            .andExpect(status().isOk());
    }

    @Test
    void managerCanCreateOrder() throws Exception {

        mockJwt("manager-token", "MANAGER");

        when(orderService.createOrder(
            1L, 2, "Vijayawada Warehouse"))
            .thenReturn(createOrder());

        mockMvc.perform(post("/api/orders")
                .header("Authorization", "Bearer manager-token")
                .param("productId", "1")
                .param("quantity", "2")
                .param("warehouseName", "Vijayawada Warehouse"))
            .andExpect(status().isOk());
    }

    @Test
    void accessWithInvalidTokenDenied() throws Exception {

        when(jwtTokenProvider.validateToken("invalid-token"))
            .thenThrow(new RuntimeException("Invalid token"));

        mockMvc.perform(get("/api/orders")
                .header("Authorization", "Bearer invalid-token"))
            .andExpect(status().isForbidden());
    }

    @Test
    void userCanGetOrderById() throws Exception {

        mockJwt("user-token", "USER");

        when(orderService.getOrderById(1L))
            .thenReturn(createOrder());

        mockMvc.perform(get("/api/orders/1")
                .header("Authorization", "Bearer user-token"))
            .andExpect(status().isOk());
    }
}
