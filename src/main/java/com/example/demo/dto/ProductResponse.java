package com.example.demo.dto;

public class ProductResponse {

    private long id;
    private String name;
    private double price;
    private Long categoryId;
    private String categoryName;
    private int stock;

    public ProductResponse( long id, String name, double price ) {
        this(id, name, price, null, null);
    }

    public ProductResponse( long id, String name, double price, Long categoryId, String categoryName){
        this.id = id;
        this.name = name;
        this.price = price;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public long getId() {return id; }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public Long getCategoryId() { return categoryId; }

    public String getCategoryName() { return categoryName; }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
