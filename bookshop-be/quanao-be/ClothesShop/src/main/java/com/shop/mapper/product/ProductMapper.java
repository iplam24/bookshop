package com.shop.mapper.product;

import com.shop.dto.product.ProductDTO;
import com.shop.dto.product.ProductRequestDTO;
import com.shop.dto.product.ProductVariantDTO;
import com.shop.entity.Product;
import com.shop.entity.ProductImage;
import com.shop.entity.ProductVariant;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "category", source = "category.name")
    @Mapping(target = "imageUrls", source = "images", qualifiedByName = "imagesToImageUrls")
    @Mapping(target = "variants", expression = "java(mapVariants(product.getVariants()))")
    ProductDTO toDTO(Product product);

    List<ProductDTO> toDTOList(List<Product> products);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Product toEntity(ProductRequestDTO requestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    void updateEntityFromDTO(ProductRequestDTO requestDTO, @MappingTarget Product product);

    @Named("imagesToImageUrls")
    default List<String> imagesToImageUrls(List<ProductImage> images) {
        if (images == null || images.isEmpty()) return Collections.emptyList();
        return images.stream().map(ProductImage::getImageUrl).collect(Collectors.toList());
    }

    default List<ProductVariantDTO> mapVariants(List<ProductVariant> variants) {
        if (variants == null) return Collections.emptyList();
        return variants.stream().map(this::toVariantDTO).collect(Collectors.toList());
    }

    ProductVariantDTO toVariantDTO(ProductVariant variant);
    ProductVariant toVariantEntity(ProductVariantDTO dto);
}
