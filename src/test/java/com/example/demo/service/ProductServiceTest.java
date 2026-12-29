package com.example.demo.service;

import com.example.demo.Product;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.exception.ProductNotFoundException;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.mockito.InjectMocks;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;


@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Mock
    private CategoryRepository categoryRepository;

    @Test
    void testGetProductById() {

        Product product = new Product(1L, "Laptop", 60000);

        when(productRepository.findByIdWithCategory(1L)).thenReturn(Optional.of(product));

        ProductResponse result = productService.getProductById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Laptop", result.getName());
        assertEquals(60000.0, result.getPrice());

        verify(productRepository, times(1)).findByIdWithCategory(1L);
    }

    @Test
    void testGetProductByIdNotFound() {

        when(productRepository.findByIdWithCategory(999L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(999L));

        verify(productRepository).findByIdWithCategory(999L);
    }

    @Test
    void testAddProduct() {

        ProductRequest request = new ProductRequest();
        request.setName("Mouse");
        request.setPrice(1000);

        Product savedProduct = new Product(1L, "Mouse", 1000);

        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        ProductResponse result = productService.addProduct(request);

        assertEquals(1L, result.getId());
        assertEquals("Mouse", result.getName());
        assertEquals(1000.0, result.getPrice());

        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateProduct() {
        ProductRequest request = new ProductRequest();
        request.setName("gamingLaptop");
        request.setPrice(70000);

        Product oldProduct = new Product(1L, "laptop", 50000);

        Product newProduct = new Product(1L, "gamingLaptop", 70000);

        when(productRepository.findById(1L)).thenReturn(Optional.of(oldProduct));

        when(productRepository.save(any(Product.class))).thenReturn(newProduct);

        ProductResponse result = productService.updateProduct(1L, request);

        assertEquals(1L, result.getId());
        assertEquals("gamingLaptop", result.getName());
        assertEquals(70000.0, result.getPrice());

        verify(productRepository, times(1)).findById(1L);

        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void testUpdateProductNotFound() {

        ProductRequest request = new ProductRequest();
        request.setName("gamingLaptop");
        request.setPrice(70000);

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class, () -> productService.updateProduct(999L, request)
        );

        verify(productRepository).findById(999L);

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testDeleteProduct() {
        when(productRepository.existsById(1L)).thenReturn(true);

        boolean result = productService.deleteProduct(1L);

        assertTrue(result);

        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void testDeleteProductNotFound() {
        when(!productRepository.existsById(999L)).thenReturn(false);

        boolean result = productService.deleteProduct(999L);

        assertFalse(result);

        verify(productRepository).existsById(999L);
        verify(productRepository, never()).deleteById(999L);
    }
}