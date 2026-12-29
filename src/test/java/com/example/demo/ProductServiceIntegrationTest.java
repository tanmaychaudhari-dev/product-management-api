package com.example.demo;

import com.example.demo.dto.ProductResponse;
import com.example.demo.Product;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class ProductServiceIntegrationTest {

    @Autowired
    private ProductService productservice;

    @Autowired
    private ProductRepository productrepository;

    private Product savedProduct;

    @BeforeEach
    void setUp() {
        Product product = new Product();
        product.setName("Laptop");
        product.setPrice(50000.0);

        savedProduct = productrepository.save(product);
    }

    @Test
    void getProductById_ShouldReturnProduct() {

        ProductResponse response =
                productservice.getProductById(savedProduct.getId());

        assertEquals(savedProduct.getId(), response.getId());
        assertEquals("Laptop", response.getName());
        assertEquals(50000.0, response.getPrice());
    }
}