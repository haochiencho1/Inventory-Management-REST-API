package com.example.inventory.repository;

import java.util.List;
import java.util.Optional;

import com.example.inventory.model.Product;

public interface ProductRepository {

    List<Product> findAll();

    Optional<Product> findById(Long id);

    Optional<Product> findBySku(String sku);

    Product save(Product product);

    void deleteById(Long id);
}
