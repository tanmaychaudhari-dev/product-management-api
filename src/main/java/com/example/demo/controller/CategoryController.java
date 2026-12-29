package com.example.demo.controller;

import com.example.demo.dto.CategoryRequest;
import com.example.demo.dto.CategoryResponse;
import com.example.demo.service.CategoryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Categories",
        description = "Category management operations"
)
@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(
            CategoryService categoryService) {

        this.categoryService = categoryService;
    }

    @PostMapping
    @Operation(
            summary = "Add category by ID",
            description = "Adds new category in the database"
    )
    public CategoryResponse addCategory(@Valid @RequestBody CategoryRequest request) {

        return categoryService.addCategory(request);
    }

    @GetMapping
    @Operation(
            summary = "Get all categories",
            description = "Retrieves all categories "
    )
    public List<CategoryResponse> getAllCategories() {

        return categoryService.getAllCategorries();
    }
}
