package com.example.groceryshop.models;
import java.util.ArrayList;
import java.util.List;

public class GroceryProduct {
    private List<GroceryProduct> products;

    public GroceryProduct() {

    }

    public GroceryProduct(String name, String url) {
        this.products = new ArrayList<>();
        initializeProducts();  // Call method to add frequently used products
    }

    private void initializeProducts() {
        products.add(new GroceryProduct("Milk", "https://example.com/images/milk.jpg"));
        products.add(new GroceryProduct("Bread", "https://example.com/images/bread.jpg"));
        products.add(new GroceryProduct("Eggs", "https://example.com/images/eggs.jpg"));
        products.add(new GroceryProduct("Butter", "https://example.com/images/butter.jpg"));
        products.add(new GroceryProduct("Cheese", "https://example.com/images/cheese.jpg"));
        products.add(new GroceryProduct("Fruits", "https://example.com/images/fruits.jpg"));
        products.add(new GroceryProduct("Vegetables", "https://example.com/images/vegetables.jpg"));
        products.add(new GroceryProduct("Rice", "https://example.com/images/rice.jpg"));
        products.add(new GroceryProduct("Pasta", "https://example.com/images/pasta.jpg"));
        products.add(new GroceryProduct("Cereal", "https://example.com/images/cereal.jpg"));
    }
}

class MyExample {
    public void someMethod() {
        GroceryProduct groceryProduct = new GroceryProduct();
        // You can also instantiate a grocery product with name and image URL
        GroceryProduct milk = new GroceryProduct("Milk", "https://example.com/images/milk.jpg");
    }
}

