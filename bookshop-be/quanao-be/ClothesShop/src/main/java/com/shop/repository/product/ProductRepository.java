package com.shop.repository.product;

import com.shop.entity.Product;
import org.springframework.data.domain.Page; // <-- Import này
import org.springframework.data.domain.Pageable; // <-- Import này
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Hàm cũ (lấy tất cả) sẽ được thay thế bằng hàm mới hỗ trợ Page
    // List<Product> findByCategory(String category);

    // 1. Lấy tất cả sản phẩm, có phân trang
    Page<Product> findAll(Pageable pageable);

    // 2. Lấy sản phẩm theo category, có phân trang
    Page<Product> findByCategory_NameIgnoreCase(String categoryName, Pageable pageable);
}