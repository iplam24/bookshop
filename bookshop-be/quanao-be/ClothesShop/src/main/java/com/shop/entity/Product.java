package com.shop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "products")
@SQLDelete(sql = "UPDATE products SET is_deleted = true WHERE id = ?")
@Where(clause = "is_deleted = false")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Lob
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // ========== THÔNG TIN SÁCH ==========
    // Tác giả
    private String author;

    // Nhà xuất bản
    private String publisher;

    // Mã ISBN
    @Column(unique = true)
    private String isbn;

    // Năm xuất bản
    private Integer publicationYear;

    // Số trang
    private Integer pageCount;

    // Ngôn ngữ (vd: vi, en, zh,...)
    private String language;
    // ====================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "is_deleted", nullable = false)
    private boolean deleted = false;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductVariant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductImage> images = new ArrayList<>();

    // Thêm một biến thể vào sản phẩm (mặc định vẫn dùng color/size như cũ)
    public void addVariant(String color, String size, int stock) {
        ProductVariant variant = ProductVariant.builder()
                .color(color)
                .size(size)
                .stockQuantity(stock)
                .product(this)
                .build();
        this.variants.add(variant);
    }

    // Thêm một ảnh vào sản phẩm
    public void addImage(String url) {
        ProductImage image = ProductImage.builder()
                .imageUrl(url)
                .product(this)
                .build();
        this.images.add(image);
    }
}
