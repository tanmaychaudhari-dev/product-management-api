package com.example.demo.controller;

import com.example.demo.Product;
import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.service.ProductService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Products",
        description = "Product management operations"
)
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productservice;

    public ProductController(ProductService productservice){
        this.productservice = productservice;
    }


    @GetMapping
    @Operation(
            summary = "Get all products",
            description = "Retrieves all the products"
    )
    public List<ProductResponse> getAllProducts() {
        return productservice.getAllProducts();
    }



    @GetMapping("/{id}")
    @Operation(
            summary = "Get product by ID",
            description = "Retrieves a product using its unique ID"
    )
    public ProductResponse getProductById(@PathVariable Long id) {
        return productservice.getProductById(id);
    }



    @GetMapping("/page")
    @Operation(
            summary = "Get all products on page",
            description = "Retrieves all the products on page"
    )
    public Page<ProductResponse> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {
        
        return productservice.getProducts(page, size, sortBy, direction);
    }





    @PostMapping
    @Operation(summary = "Create a product")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Product created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request"
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Authentication required"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Admin access required"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Category not found"
            )
    })
    public ProductResponse addProduct(
            @Valid @RequestBody ProductRequest request) {

        return productservice.addProduct(request);
    }





    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete product by ID",
            description = "Deletes a product using its unique ID"
    )
    public String deleteProduct(@PathVariable Long id) {
        boolean Deleted = productservice.deleteProduct(id);

        if (Deleted){
            return "Product deleted successfully";
        }
        return "Product not found";
    }




    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @Operation(
            summary = "Update product by ID",
            description = "Updates a product using its unique ID"
    )
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request){
        return productservice.updateProduct(id,request);
    }




    @GetMapping("/category/{categoryId}")
    @Operation(
            summary = "Get product by category id",
            description = "Retrieves a product using its category ID"
    )
    public List<ProductResponse> getProductsByCategory(
            @PathVariable Long categoryId) {

        return productservice.getProductsByCategory(categoryId);
    }




    @GetMapping("/search")
    @Operation(
            summary = "Get product by Filters",
            description = "Retrieves a product using provided filters"
    )
    public Page<ProductResponse> searchProducts(

            @RequestParam(required = false) String name,

            @RequestParam(required = false) Double minPrice,

            @RequestParam(required = false) Double maxPrice,

            @RequestParam(required = false) Long categoryId,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "id") String sortBy,

            @RequestParam(defaultValue = "asc") String direction) {

        return productservice.searchProducts(
                name,
                minPrice,
                maxPrice,
                categoryId,
                page,
                size,
                sortBy,
                direction
        );
    }


}
