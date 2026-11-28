
package com.omnistock.product.controller;

import com.omnistock.product.entity.Product;
import com.omnistock.product.service.ProductService;
import com.omnistock.product.security.JwtTokenProvider;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    // Mock JWT provider required by JwtAuthenticationFilter
    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    // Test 1: Get all products
    @Test
    void testGetAllProducts() throws Exception {

        Product product = new Product(
                "Laptop",
                "LAP101",
                "Dell Laptop",
                new BigDecimal("55000"),
                "Electronics"
        );

        when(productService.getAllProducts())
                .thenReturn(List.of(product));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[0].sku").value("LAP101"));
    }

    // Test 2: Get product by ID
    @Test
    void testGetProductById() throws Exception {

        Product product = new Product(
                "Laptop",
                "LAP101",
                "Dell Laptop",
                new BigDecimal("55000"),
                "Electronics"
        );

        when(productService.getProductById(1L))
                .thenReturn(product);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.sku").value("LAP101"));
    }

    // Test 3: Create a new product
    @Test
    void testCreateProduct() throws Exception {

        Product product = new Product(
                "Laptop",
                "LAP101",
                "Dell Laptop",
                new BigDecimal("55000"),
                "Electronics"
        );

        when(productService.createProduct(any(Product.class)))
                .thenReturn(product);

        String json = """
                {
                    "name": "Laptop",
                    "sku": "LAP101",
                    "description": "Dell Laptop",
                    "price": 55000,
                    "category": "Electronics"
                }
                """;

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.sku").value("LAP101"));
    }

    // Test 4: Validate product input
    @Test
    void testCreateProductWithInvalidData() throws Exception {

        String json = """
                {
                    "name": "",
                    "sku": "LAP101",
                    "description": "Dell Laptop",
                    "price": 55000,
                    "category": "Electronics"
                }
                """;

        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());

        verify(productService, never())
                .createProduct(any(Product.class));
    }

    // Test 5: Delete a product
    @Test
    void testDeleteProduct() throws Exception {

        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        verify(productService, times(1))
                .deleteProduct(1L);
    }
}
