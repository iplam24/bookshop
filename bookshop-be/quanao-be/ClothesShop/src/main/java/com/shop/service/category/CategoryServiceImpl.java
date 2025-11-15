// src/main/java/com/shop/service/category/CategoryServiceImpl.java
package com.shop.service.category;

import com.shop.dto.category.CategoryDTO;
import com.shop.dto.category.CategoryRequestDTO;
import com.shop.exception.ResourceNotFoundException;
import com.shop.mapper.category.CategoryMapper;
import com.shop.entity.Category;
import com.shop.repository.category.CategoryRepository;
import com.shop.utils.SlugUtils; // <-- IMPORT SLUG UTILS
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> findAllCategories() {
        return categoryMapper.toDTOList(categoryRepository.findAll());
    }

    @Override
    public CategoryDTO createCategory(CategoryRequestDTO request) {
        Category category = new Category();
        category.setName(request.getName());
        category.setSlug(SlugUtils.toSlug(request.getName())); // <-- TẠO VÀ SET SLUG
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        return categoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public CategoryDTO updateCategory(Long id, CategoryRequestDTO request) {
        Category category = findCategoryEntityById(id);
        category.setName(request.getName());
        category.setSlug(SlugUtils.toSlug(request.getName())); // <-- CẬP NHẬT SLUG KHI UPDATE
        category.setUpdatedAt(LocalDateTime.now());
        return categoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found with id: " + id);
        }
        categoryRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDTO findCategoryById(Long id) {
        Category category = findCategoryEntityById(id);
        return categoryMapper.toDTO(category);
    }

    @Override
    @Transactional(readOnly = true)
    public Category findCategoryEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> findAllPublicCategories() {
        return categoryMapper.toDTOList(categoryRepository.findAll());
    }
}