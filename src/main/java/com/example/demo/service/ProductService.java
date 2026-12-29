package com.example.demo.service;

import com.example.demo.Category;
import com.example.demo.Product;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.exception.CategoryNotFoundException;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.specification.ProductSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import com.example.demo.exception.ProductNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productrepository;
    private final CategoryRepository categoryRepository;
    private static final Logger logger =
            LoggerFactory.getLogger(ProductService.class);

    public ProductService(ProductRepository productrepository, CategoryRepository categoryRepository) {

        this.productrepository = productrepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {

        logger.debug("Fetching all products");

        return productrepository.findAllWithCategory()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(int page, int size, String sortBy, String direction) {

        Sort sort = Sort.by(
                Sort.Direction.fromString(direction),
                sortBy
        );

        Pageable pageable = PageRequest.of(page , size, sort);

        return productrepository.findAll(pageable)
                        .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {

        logger.debug("Fetching product with ID: {}", id);

        Product product = productrepository.findByIdWithCategory(id).orElseThrow(() -> new ProductNotFoundException("Product not found with id " + id));

        return mapToResponse(product);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse addProduct(ProductRequest request) {

        logger.debug("Creating product: {}", request.getName());

        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());

        if (request.getCategoryId() != null) {

            Category category = categoryRepository
                    .findById(request.getCategoryId())
                    .orElseThrow(() ->
                            new CategoryNotFoundException(
                                    request.getCategoryId()
                            ));
            product.setCategory(category);
        }

        product.setStock(request.getStock());

        Product savedProduct = productrepository.save(product);

        logger.info("Product created with ID: {}",
                savedProduct.getId());

        return mapToResponse(savedProduct);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public boolean deleteProduct(Long id) {

        if (!productrepository.existsById(id)) {
            return false;
        }

        productrepository.deleteById(id);

        logger.info("Product deleted with ID: {}", id);

        return true;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        logger.debug("Updating product with ID: {}", id);

        Product product = productrepository.findById(id).orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        product.setName(request.getName());
        product.setPrice(request.getPrice());

        if (request.getCategoryId() != null) {

            Category category = categoryRepository
                    .findById(request.getCategoryId())
                    .orElseThrow(() ->
                            new CategoryNotFoundException(
                                    request.getCategoryId()
                            ));

            product.setCategory(category);
        }

        product.setStock(request.getStock());

        Product updatedProduct = productrepository.save(product);

        logger.info("Product updated with ID: {}", id);

        return mapToResponse(updatedProduct);

    }

    public List<ProductResponse> getProductsByCategory(
            Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new CategoryNotFoundException(categoryId);
        }

        return productrepository
                .findByCategoryId(categoryId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(
            String name,
            Double minPrice,
            Double maxPrice,
            Long categoryId,
            int page,
            int size,
            String sortBy,
            String direction) {

        logger.debug(
                "Searching products: minPrice={}, maxPrice={}, categoryId={}",
                minPrice, maxPrice, categoryId
        );

        if (minPrice != null && maxPrice != null
                && minPrice > maxPrice) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum price cannot exceed maximum price"
            );
        }

        Specification<Product> spec =
                (root, query, cb) -> cb.conjunction();

        if (name != null && !name.isBlank()) {

            spec = spec.and(
                    ProductSpecification.hasName(name)
            );
        }

        if (minPrice != null) {

            spec = spec.and(
                    ProductSpecification.hasMinPrice(minPrice)
            );
        }

        if (maxPrice != null) {

            spec = spec.and(
                    ProductSpecification.hasMaxPrice(maxPrice)
            );
        }

        if (categoryId != null) {

            spec = spec.and(
                    ProductSpecification.hasCategory(categoryId)
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.fromString(direction),
                        sortBy
                )
        );

        return productrepository
                .findAll(spec, pageable)
                .map(this::mapToResponse);
    }

    private ProductResponse mapToResponse(Product product) {

        Category category = product.getCategory();

        ProductResponse response = new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                category != null ? category.getId() : null,
                category != null ? category.getName() : null
        );

        response.setStock(product.getStock());

        return response;
    }


}
