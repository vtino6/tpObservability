package com.example.userprofiling.service;

import com.example.userprofiling.entity.Product;
import com.example.userprofiling.exception.ProductAlreadyExistsException;
import com.example.userprofiling.exception.ProductNotFoundException;
import com.example.userprofiling.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
    
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }
    
    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        List<Product> products = productRepository.findAll();
        log.debug("Retrieved {} products", products.size());
        return products;
    }
    
    public Product getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);
        return productRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Product not found with ID: {}", id);
                throw new ProductNotFoundException("Product not found with ID: " + id);
            });
    }
    
    @Transactional
    public Product addProduct(Product product) {
        log.info("Adding new product: {}", product.getName());
        log.debug("Product details - Name: {}, Price: {}, Expiration Date: {}", 
            product.getName(), product.getPrice(), product.getExpirationDate());
        
        if (product.getId() != null && productRepository.existsById(product.getId())) {
            log.error("Product with ID {} already exists", product.getId());
            throw new ProductAlreadyExistsException("Product with ID " + product.getId() + " already exists");
        }
        
        Product savedProduct = productRepository.save(product);
        log.info("Product added successfully with ID: {}", savedProduct.getId());
        return savedProduct;
    }
    
    @Transactional
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        
        if (!productRepository.existsById(id)) {
            log.warn("Product not found with ID: {}", id);
            throw new ProductNotFoundException("Product not found with ID: " + id);
        }
        
        productRepository.deleteById(id);
        log.info("Product deleted successfully with ID: {}", id);
    }
    
    @Transactional
    public Product updateProduct(Long id, Product product) {
        log.info("Updating product with ID: {}", id);
        log.debug("Updated product details - Name: {}, Price: {}, Expiration Date: {}", 
            product.getName(), product.getPrice(), product.getExpirationDate());
        
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Product not found with ID: {}", id);
                throw new ProductNotFoundException("Product not found with ID: " + id);
            });
        
        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setExpirationDate(product.getExpirationDate());
        
        Product updatedProduct = productRepository.save(existingProduct);
        log.info("Product updated successfully with ID: {}", updatedProduct.getId());
        return updatedProduct;
    }
}

