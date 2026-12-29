package com.example.demo.service;

import com.example.demo.Category;
import com.example.demo.dto.CategoryRequest;
import com.example.demo.dto.CategoryResponse;
import com.example.demo.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private static final Logger logger =
            LoggerFactory.getLogger(CategoryService.class);

    public CategoryService(
            CategoryRepository categoryRepository) {

        this.categoryRepository = categoryRepository;
    }

    public CategoryResponse addCategory(CategoryRequest request) {

        logger.debug("Creating category: {}", request.getName());

        if (categoryRepository.existsByName(request.getName())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category already exists"
            );
        }

        Category category = new Category();
        category.setName(request.getName());

        Category savedCategory = categoryRepository.save(category);

        logger.info("Category created with ID: {}", savedCategory.getId());

        return new CategoryResponse(
                savedCategory.getId(),
                savedCategory.getName());
    }

    public List<CategoryResponse> getAllCategorries() {

        logger.debug("Fetching all categories");

        return categoryRepository.findAll()
                .stream()
                .map(category -> new CategoryResponse(
                        category.getId(),
                        category.getName()))
                .toList();
    }





}
