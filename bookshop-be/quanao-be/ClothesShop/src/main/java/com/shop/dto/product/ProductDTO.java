package com.shop.dto.product;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;

    // ========== THÔNG TIN SÁCH ==========
    private String author;
    private String publisher;
    private String isbn;
    private Integer publicationYear;
    private Integer pageCount;
    private String language;
    // ====================================

    private List<String> imageUrls;
    private List<ProductVariantDTO> variants;

    // Tự động tính tổng tồn kho để hiển thị ra bên ngoài cho tiện
    public int getTotalStock() {
        if (variants == null) return 0;
        return variants.stream().mapToInt(ProductVariantDTO::getStockQuantity).sum();
    }
}
