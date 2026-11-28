
package com.omnistock.inventory.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnistock.inventory.entity.Inventory;
import com.omnistock.inventory.security.JwtTokenProvider;
import com.omnistock.inventory.service.InventoryService;

@WebMvcTest(InventoryController.class)
@AutoConfigureMockMvc(addFilters = false)
@TestPropertySource(properties = "internal.service.key=test-internal-key")
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InventoryService inventoryService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    // 1. Test adding inventory
    @Test
    void testAddInventory() throws Exception {

        Inventory inventory = new Inventory(1L, 50, "Warehouse A");

        when(inventoryService.addInventory(
                org.mockito.ArgumentMatchers.any(Inventory.class)))
                .thenReturn(inventory);

        mockMvc.perform(post("/api/inventory")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventory)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.quantity").value(50));
    }

    // 2. Test getting all inventory
    @Test
    void testGetAllInventory() throws Exception {

        List<Inventory> inventoryList = Arrays.asList(
                new Inventory(1L, 50, "Warehouse A"),
                new Inventory(2L, 30, "Warehouse B")
        );

        when(inventoryService.getAllInventory())
                .thenReturn(inventoryList);

        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // 3. Test getting inventory by product ID
    @Test
    void testGetInventoryByProductId() throws Exception {

        List<Inventory> inventoryList = Collections.singletonList(
                new Inventory(1L, 50, "Warehouse A")
        );

        when(inventoryService.getByProductId(1L))
                .thenReturn(inventoryList);

        mockMvc.perform(get("/api/inventory/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].quantity").value(50));
    }

    // 4. Test getting inventory by product and warehouse
    @Test
    void testGetByProductAndWarehouse() throws Exception {

        Inventory inventory = new Inventory(1L, 50, "Warehouse A");

        when(inventoryService.getByProductAndWarehouse(
                1L, "Warehouse A"))
                .thenReturn(inventory);

        mockMvc.perform(get("/api/inventory/1/warehouse")
                .param("warehouseName", "Warehouse A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(50));
    }

    // 5. Test adding stock
    @Test
    void testAddStock() throws Exception {

        Inventory inventory = new Inventory(1L, 70, "Warehouse A");

        when(inventoryService.addStock(1L, "Warehouse A", 20))
                .thenReturn(inventory);

        mockMvc.perform(put("/api/inventory/1/add")
                .param("warehouseName", "Warehouse A")
                .param("qty", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(70));
    }

    // 6. Test reducing stock
    @Test
    void testReduceStock() throws Exception {

        Inventory inventory = new Inventory(1L, 30, "Warehouse A");

        when(inventoryService.reduceStock(1L, "Warehouse A", 20))
                .thenReturn(inventory);

        mockMvc.perform(put("/api/inventory/1/reduce")
                .param("warehouseName", "Warehouse A")
                .param("qty", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(30));
    }

    // 7. Test internal reduce with invalid key
    @Test
    void testInternalReduceWithInvalidKey() throws Exception {

        mockMvc.perform(post("/api/inventory/internal/reduce")
                .header("X-Internal-Key", "wrong-key")
                .param("productId", "1")
                .param("warehouseName", "Warehouse A")
                .param("qty", "10"))
                .andExpect(status().isForbidden());
    }

    // 8. Test internal reduce with valid key
    @Test
    void testInternalReduceWithValidKey() throws Exception {

        Inventory inventory = new Inventory(1L, 40, "Warehouse A");

        when(inventoryService.reduceStock(1L, "Warehouse A", 10))
                .thenReturn(inventory);

        mockMvc.perform(post("/api/inventory/internal/reduce")
                .header("X-Internal-Key", "test-internal-key")
                .param("productId", "1")
                .param("warehouseName", "Warehouse A")
                .param("qty", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(40));
    }

    // 9. Test adjusting stock
    @Test
    void testAdjustStock() throws Exception {

        Inventory inventory = new Inventory(1L, 100, "Warehouse A");

        when(inventoryService.adjustStock(1L, "Warehouse A", 100))
                .thenReturn(inventory);

        mockMvc.perform(put("/api/inventory/1/adjust")
                .param("warehouseName", "Warehouse A")
                .param("newQuantity", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(100));
    }
}
