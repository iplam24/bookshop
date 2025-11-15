package com.shop.repository.category;

import com.shop.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Tìm danh mục theo tên (để kiểm tra trùng lặp khi tạo)
    Optional<Category> findByNameIgnoreCase(String name);
}