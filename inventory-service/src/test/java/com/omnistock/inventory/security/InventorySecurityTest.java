
package com.omnistock.inventory.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnistock.inventory.controller.InventoryController;
import com.omnistock.inventory.entity.Inventory;
import com.omnistock.inventory.service.InventoryService;

@WebMvcTest(InventoryController.class)
@AutoConfigureMockMvc
@Import({
    SecurityConfig.class,
    JwtAuthenticationFilter.class
})
@TestPropertySource(properties = {
    "internal.service.key=test-internal-key"
})
class InventorySecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InventoryService inventoryService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    private static final String TOKEN = "valid-test-token";

    // Prepare a mocked JWT user
    private void mockJwtUser(String role) {

        when(jwtTokenProvider.getUsername(TOKEN))
                .thenReturn("testuser");

        when(jwtTokenProvider.getRole(TOKEN))
                .thenReturn(role);
    }

    // 1. GET without token
    @Test
    void testGetWithoutToken() throws Exception {

        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isForbidden());
    }

    // 2. GET with USER token
    @Test
    void testGetWithUserToken() throws Exception {

        mockJwtUser("USER");

        when(inventoryService.getAllInventory())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/inventory")
                .header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk());
    }

    // 3. GET with MANAGER token
    @Test
    void testGetWithManagerToken() throws Exception {

        mockJwtUser("MANAGER");

        when(inventoryService.getAllInventory())
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/inventory")
                .header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk());
    }

    // 4. POST with USER token
    @Test
    void testPostWithUserToken() throws Exception {

        mockJwtUser("USER");

        Inventory inventory =
                new Inventory(1L, 50, "Warehouse A");

        mockMvc.perform(post("/api/inventory")
                .header("Authorization", "Bearer " + TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventory)))
                .andExpect(status().isForbidden());
    }

    // 5. POST with MANAGER token
    @Test
    void testPostWithManagerToken() throws Exception {

        mockJwtUser("MANAGER");

        Inventory inventory =
                new Inventory(1L, 50, "Warehouse A");

        when(inventoryService.addInventory(any(Inventory.class)))
                .thenReturn(inventory);

        mockMvc.perform(post("/api/inventory")
                .header("Authorization", "Bearer " + TOKEN)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventory)))
                .andExpect(status().isOk());
    }

    // 6. PUT with USER token
    @Test
    void testPutWithUserToken() throws Exception {

        mockJwtUser("USER");

        mockMvc.perform(put("/api/inventory/1/add")
                .header("Authorization", "Bearer " + TOKEN)
                .param("warehouseName", "Warehouse A")
                .param("qty", "10"))
                .andExpect(status().isForbidden());
    }

    // 7. PUT with MANAGER token
    @Test
    void testPutWithManagerToken() throws Exception {

        mockJwtUser("MANAGER");

        Inventory inventory =
                new Inventory(1L, 60, "Warehouse A");

        when(inventoryService.addStock(1L, "Warehouse A", 10))
                .thenReturn(inventory);

        mockMvc.perform(put("/api/inventory/1/add")
                .header("Authorization", "Bearer " + TOKEN)
                .param("warehouseName", "Warehouse A")
                .param("qty", "10"))
                .andExpect(status().isOk());
    }

    // 8. Internal reduce with valid key
    @Test
    void testInternalReduceWithValidKey() throws Exception {

        Inventory inventory =
                new Inventory(1L, 40, "Warehouse A");

        when(inventoryService.reduceStock(1L, "Warehouse A", 10))
                .thenReturn(inventory);

        mockMvc.perform(post("/api/inventory/internal/reduce")
                .header("X-Internal-Key", "test-internal-key")
                .param("productId", "1")
                .param("warehouseName", "Warehouse A")
                .param("qty", "10"))
                .andExpect(status().isOk());
    }

    // 9. Internal reduce with invalid key
    @Test
    void testInternalReduceWithInvalidKey() throws Exception {

        mockMvc.perform(post("/api/inventory/internal/reduce")
                .header("X-Internal-Key", "wrong-key")
                .param("productId", "1")
                .param("warehouseName", "Warehouse A")
                .param("qty", "10"))
                .andExpect(status().isForbidden());
    }
}
