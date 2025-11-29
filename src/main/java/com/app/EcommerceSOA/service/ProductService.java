package com.app.EcommerceSOA.service;

import com.app.EcommerceSOA.model.Product;
import com.app.EcommerceSOA.model.Category;
import com.app.EcommerceSOA.dto.ProductRequest;
import com.app.EcommerceSOA.repository.ProductRepository;
import com.app.EcommerceSOA.repository.CategoryRepository;
import com.app.EcommerceSOA.repository.UserRepository;
import com.app.EcommerceSOA.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public Product createProduct(ProductRequest request) {
        // Fetch the category from database
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId()));

        // Build the product entity
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(category)
                .imageUrl(request.getImageUrl())
                .sellerId(request.getSellerId())
                .build();

        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(productDetails.getName());
        product.setDescription(productDetails.getDescription());
        product.setPrice(productDetails.getPrice());
        product.setCategory(productDetails.getCategory());
        product.setImageUrl(productDetails.getImageUrl());

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Map<String, Object>> getTopFavoritedProducts(int limit) {
        // Get all users
        List<User> allUsers = userRepository.findAll();

        // Count favorites for each product
        Map<Long, Integer> favoriteCounts = new HashMap<>();
        for (User user : allUsers) {
            if (user.getFavorites() != null) {
                for (String productIdStr : user.getFavorites()) {
                    try {
                        Long productId = Long.parseLong(productIdStr);
                        favoriteCounts.put(productId, favoriteCounts.getOrDefault(productId, 0) + 1);
                    } catch (NumberFormatException e) {
                        // Skip invalid product IDs
                    }
                }
            }
        }

        // Sort by count and get top products
        List<Map<String, Object>> topProducts = favoriteCounts.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    Optional<Product> product = productRepository.findById(entry.getKey());
                    if (product.isPresent()) {
                        result.put("product", product.get());
                        result.put("favoriteCount", entry.getValue());
                    }
                    return result;
                })
                .filter(map -> map.containsKey("product"))
                .collect(Collectors.toList());

        return topProducts;
    }
}
