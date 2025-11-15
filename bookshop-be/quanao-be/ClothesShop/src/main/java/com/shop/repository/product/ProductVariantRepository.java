package com.shop.repository.product;

import com.shop.entity.ProductVariant;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    // Ghi đè hàm findById để thêm khóa
    // Khi gọi hàm này, dòng dữ liệu trong DB sẽ bị khóa cho đến khi transaction kết thúc
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Override
    Optional<ProductVariant> findById(Long id);
}