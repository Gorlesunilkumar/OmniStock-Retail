package com.omnistock.product.service;

import com.omnistock.product.entity.Product;
import com.omnistock.product.exception.ProductNotFoundException;
import com.omnistock.product.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public Product createProduct(Product product) {

        if (productRepository.existsBySku(product.getSku())) {
            throw new IllegalArgumentException(
                    "Product with SKU already exists: " + product.getSku()
            );
        }

        product.setActive(true);

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with id: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public Product getProductBySku(String sku) {

        return productRepository.findBySku(sku)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found with SKU: " + sku
                        )
                );
    }

    @Transactional
    public Product updateProduct(
            Long id,
            Product updatedProduct) {

        Product existingProduct = getProductById(id);

        if (!existingProduct.getSku().equals(updatedProduct.getSku())
                && productRepository.existsBySku(updatedProduct.getSku())) {

            throw new IllegalArgumentException(
                    "Product with SKU already exists: "
                            + updatedProduct.getSku()
            );
        }

        existingProduct.setName(updatedProduct.getName());
        existingProduct.setSku(updatedProduct.getSku());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setActive(updatedProduct.isActive());

        return productRepository.save(existingProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {

        Product product = getProductById(id);

        productRepository.delete(product);
    }
}