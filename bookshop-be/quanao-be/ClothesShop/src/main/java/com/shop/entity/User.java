package com.shop.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shop.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "username"),
                @UniqueConstraint(columnNames = "email")
        }
)
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    private String resetToken; // Lưu mã OTP
    private LocalDateTime resetTokenExpiry;

    // ====== QUAN HỆ VỚI ADDRESS (1 user - nhiều address) ======
    @OneToMany(
            mappedBy = "user",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @JsonIgnore
    @Builder.Default
    private List<Address> addresses = new ArrayList<>();

    // ====== QUAN HỆ VỚI CART (1 user - 1 cart) ======
    // Bên Cart cần có:
    // @OneToOne
    // @JoinColumn(name = "user_id")
    // private User user;
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private Cart cart;

    // ====== CÁC PHƯƠNG THỨC CỦA USERDETAILS ======

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // ROLE_USER, ROLE_ADMIN,...
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    // Tài khoản không hết hạn
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // Không bị khóa
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    // Mật khẩu không hết hạn
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // Tài khoản luôn bật
    @Override
    public boolean isEnabled() {
        return true;
    }
}
