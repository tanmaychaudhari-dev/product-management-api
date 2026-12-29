package com.example.demo.specification;

import com.example.demo.Product;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecification {

    public static Specification<Product> hasName(String name) {

        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                );
    }

    public static Specification<Product> hasMinPrice(
            Double minPrice) {

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.get("price"), minPrice
                );
    }

    public static Specification<Product> hasMaxPrice(
            Double maxPrice) {

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        root.get("price"), maxPrice
                );
    }

    public static Specification<Product> hasCategory(
            Long categoryId) {

        return (root, query, cb) ->
                cb.equal(
                        root.get("category").get("id"),
                        categoryId
                );
    }
}