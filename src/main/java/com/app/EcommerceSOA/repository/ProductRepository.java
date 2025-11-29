package com.app.EcommerceSOA.repository;

import com.app.EcommerceSOA.model.Category;
import com.app.EcommerceSOA.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategory(Category category);

    List<Product> findBySellerId(Long sellerId);

    List<Product> findByCategoryId(Long categoryId);
}
