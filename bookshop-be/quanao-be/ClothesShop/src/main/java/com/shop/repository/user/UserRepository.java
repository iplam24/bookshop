package com.shop.repository.user;

import com.shop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository // Đảm bảo annotation Repository có mặt
// Kế thừa JpaRepository để có đầy đủ CRUD và Paging/Sorting
public interface UserRepository extends JpaRepository<User, Long> {

    // Tìm kiếm User bằng username (dùng cho Spring Security)
    Optional<User> findByUsername(String username);

    // Kiểm tra sự tồn tại của username (dùng cho đăng ký)
    boolean existsByUsername(String username);

    // Kiểm tra sự tồn tại của email (dùng cho đăng ký)
    boolean existsByEmail(String email);

    // Tìm kiếm User bằng email (dùng cho quên mật khẩu)
    Optional<User> findByEmail(String email);
}