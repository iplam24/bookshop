package com.shop.service.product;

import com.shop.dto.product.ProductDTO;
import com.shop.dto.product.ProductRequestDTO;
import com.shop.dto.product.ProductVariantDTO;
import com.shop.dto.response.PageResponseDTO;
import com.shop.entity.Category;
import com.shop.entity.Product;
import com.shop.entity.ProductImage;
import com.shop.entity.ProductVariant;
import com.shop.exception.ResourceNotFoundException;
import com.shop.mapper.product.ProductMapper;
import com.shop.repository.category.CategoryRepository;
import com.shop.repository.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ProductDTO> getProductsPage(int page, int size, String category) {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Product> productPage;

        if (category == null || category.isBlank()) {
            productPage = productRepository.findAll(pageRequest);
        } else {
            productPage = productRepository.findByCategory_NameIgnoreCase(category, pageRequest);
        }

        List<ProductDTO> content = productMapper.toDTOList(productPage.getContent());
        PageResponseDTO<ProductDTO> response = new PageResponseDTO<>();
        response.setContent(content);
        response.setTotalPages(productPage.getTotalPages());
        response.setTotalElements(productPage.getTotalElements());
        response.setCurrentPage(productPage.getNumber());
        response.setPageSize(productPage.getSize());

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        return productMapper.toDTO(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(String category) {
        if (category == null || category.isBlank()) {
            return productMapper.toDTOList(productRepository.findAll());
        }

        List<Product> filtered = new ArrayList<>();
        for (Product p : productRepository.findAll()) {
            if (p.getCategory() != null && p.getCategory().getName() != null
                    && p.getCategory().getName().equalsIgnoreCase(category)) {
                filtered.add(p);
            }
        }
        return productMapper.toDTOList(filtered);
    }

    @Override
    public ProductDTO createProduct(ProductRequestDTO requestDTO) {
        Category category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + requestDTO.getCategoryId()));


        Product product = productMapper.toEntity(requestDTO);
        product.setCategory(category);

        // Ảnh
        if (requestDTO.getImageUrls() != null) {
            for (String url : requestDTO.getImageUrls()) {
                if (url == null || url.isBlank()) continue;
                ProductImage image = ProductImage.builder()
                        .imageUrl(url)
                        .product(product)
                        .build();
                product.getImages().add(image);
            }
        }


        if (requestDTO.getVariants() != null) {
            for (ProductVariantDTO v : requestDTO.getVariants()) {
                ProductVariant variant = productMapper.toVariantEntity(v);
                variant.setProduct(product);
                product.getVariants().add(variant);
            }
        }

        product = productRepository.save(product);
        return productMapper.toDTO(product);
    }

    @Override
    public ProductDTO updateProduct(Long id, ProductRequestDTO requestDTO) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));

        // Update các field cơ bản (bao gồm thông tin sách)
        productMapper.updateEntityFromDTO(requestDTO, existingProduct);

        // Cập nhật Category nếu có gửi lên
        if (requestDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(requestDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + requestDTO.getCategoryId()));
            existingProduct.setCategory(category);
        }

        // Cập nhật ảnh: nếu DTO gửi danh sách mới => thay toàn bộ
        if (requestDTO.getImageUrls() != null) {
            existingProduct.getImages().clear();
            for (String url : requestDTO.getImageUrls()) {
                if (url == null || url.isBlank()) continue;
                ProductImage image = ProductImage.builder()
                        .imageUrl(url)
                        .product(existingProduct)
                        .build();
                existingProduct.getImages().add(image);
            }
        }

        // Cập nhật biến thể: nếu DTO gửi danh sách mới => thay toàn bộ
        if (requestDTO.getVariants() != null) {
            existingProduct.getVariants().clear();
            for (ProductVariantDTO v : requestDTO.getVariants()) {
                ProductVariant variant = productMapper.toVariantEntity(v);
                variant.setProduct(existingProduct);
                existingProduct.getVariants().add(variant);
            }
        }

        return productMapper.toDTO(productRepository.save(existingProduct));
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        productRepository.delete(product);
    }
}
