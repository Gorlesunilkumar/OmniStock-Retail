
package com.omnistock.product.service;

import com.omnistock.product.entity.Product;
import com.omnistock.product.exception.ProductNotFoundException;
import com.omnistock.product.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    // 1. Test product creation
    @Test
    void testCreateProduct() {

        Product product = new Product(
                "Dell Laptop", "DELL101",
                "Laptop", new BigDecimal("50000"), "Electronics");

        when(productRepository.existsBySku("DELL101"))
                .thenReturn(false);

        when(productRepository.save(product))
                .thenReturn(product);

        Product result = productService.createProduct(product);

        assertThat(result.getName()).isEqualTo("Dell Laptop");
        assertThat(result.isActive()).isTrue();

        verify(productRepository).save(product);
    }

    // 2. Test duplicate SKU
    @Test
    void testDuplicateSku() {

        Product product = new Product(
                "Dell Laptop", "DELL101",
                "Laptop", new BigDecimal("50000"), "Electronics");

        when(productRepository.existsBySku("DELL101"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> productService.createProduct(product));

        verify(productRepository, never()).save(any(Product.class));
    }

    // 3. Test getting all products
    @Test
    void testGetAllProducts() {

        Product p1 = new Product(
                "Dell Laptop", "DELL101",
                "Laptop", new BigDecimal("50000"), "Electronics");

        Product p2 = new Product(
                "HP Laptop", "HP101",
                "Laptop", new BigDecimal("45000"), "Electronics");

        when(productRepository.findAll())
                .thenReturn(List.of(p1, p2));

        List<Product> result = productService.getAllProducts();

        assertThat(result).hasSize(2);
    }

    // 4. Test getting product by ID
    @Test
    void testGetProductById() {

        Product product = new Product(
                "Dell Laptop", "DELL101",
                "Laptop", new BigDecimal("50000"), "Electronics");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product result = productService.getProductById(1L);

        assertThat(result.getName()).isEqualTo("Dell Laptop");
    }

    // 5. Test product not found by ID
    @Test
    void testProductNotFoundById() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productService.getProductById(1L));
    }

    // 6. Test getting product by SKU
    @Test
    void testGetProductBySku() {

        Product product = new Product(
                "Dell Laptop", "DELL101",
                "Laptop", new BigDecimal("50000"), "Electronics");

        when(productRepository.findBySku("DELL101"))
                .thenReturn(Optional.of(product));

        Product result = productService.getProductBySku("DELL101");

        assertThat(result.getSku()).isEqualTo("DELL101");
    }

    // 7. Test product not found by SKU
    @Test
    void testProductNotFoundBySku() {

        when(productRepository.findBySku("UNKNOWN"))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productService.getProductBySku("UNKNOWN"));
    }

    // 8. Test updating product
    @Test
    void testUpdateProduct() {

        Product existing = new Product(
                "Dell Laptop", "DELL101",
                "Old Laptop", new BigDecimal("50000"), "Electronics");

        Product updated = new Product(
                "Dell Pro Laptop", "DELL102",
                "New Laptop", new BigDecimal("60000"), "Electronics");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(productRepository.existsBySku("DELL102"))
                .thenReturn(false);

        when(productRepository.save(existing))
                .thenReturn(existing);

        Product result = productService.updateProduct(1L, updated);

        assertThat(result.getName()).isEqualTo("Dell Pro Laptop");
        assertThat(result.getSku()).isEqualTo("DELL102");
        assertThat(result.getPrice()).isEqualByComparingTo("60000");
    }

    // 9. Test duplicate SKU during update
    @Test
    void testUpdateWithDuplicateSku() {

        Product existing = new Product(
                "Dell Laptop", "DELL101",
                "Laptop", new BigDecimal("50000"), "Electronics");

        Product updated = new Product(
                "HP Laptop", "HP101",
                "Laptop", new BigDecimal("45000"), "Electronics");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(productRepository.existsBySku("HP101"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> productService.updateProduct(1L, updated));
    }

    // 10. Test deleting product
    @Test
    void testDeleteProduct() {

        Product product = new Product(
                "Dell Laptop", "DELL101",
                "Laptop", new BigDecimal("50000"), "Electronics");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).delete(product);
    }
}
