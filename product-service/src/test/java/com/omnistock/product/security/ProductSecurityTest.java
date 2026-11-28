
package com.omnistock.product.security;

import com.omnistock.product.controller.ProductController;
import com.omnistock.product.entity.Product;
import com.omnistock.product.service.ProductService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtTokenProvider.class
})
@TestPropertySource(properties =
        "jwt.secret=01234567890123456789012345678901")
class ProductSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    private static final String SECRET =
            "01234567890123456789012345678901";

    // Generate JWT token
    private String generateToken(String username, String role) {

        SecretKey key = Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(key)
                .compact();
    }

    // Test 1: Request without token
    @Test
    void testRequestWithoutToken() throws Exception {

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }

    // Test 2: USER can view products
    @Test
    void testUserCanViewProducts() throws Exception {

        Product product = new Product(
                "Laptop",
                "LAP101",
                "Dell Laptop",
                new BigDecimal("55000"),
                "Electronics"
        );

        when(productService.getAllProducts())
                .thenReturn(List.of(product));

        String token = generateToken("user1", "USER");

        mockMvc.perform(get("/api/products")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Laptop"));
    }

    // Test 3: USER cannot create products
    @Test
    void testUserCannotCreateProduct() throws Exception {

        String token = generateToken("user1", "USER");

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
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isForbidden());

        verify(productService, never())
                .createProduct(any(Product.class));
    }

    // Test 4: MANAGER can create products
    @Test
    void testManagerCanCreateProduct() throws Exception {

        Product product = new Product(
                "Laptop",
                "LAP101",
                "Dell Laptop",
                new BigDecimal("55000"),
                "Electronics"
        );

        when(productService.createProduct(any(Product.class)))
                .thenReturn(product);

        String token = generateToken("manager1", "MANAGER");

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
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    // Test 5: Invalid token is rejected
    @Test
    void testInvalidToken() throws Exception {

        mockMvc.perform(get("/api/products")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }
}
