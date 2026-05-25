package com.financemanager.service;

import com.financemanager.dto.CategoryRequest;
import com.financemanager.dto.CategoryResponse;
import com.financemanager.entity.Category;
import com.financemanager.entity.CategoryType;
import com.financemanager.entity.User;
import com.financemanager.exception.DuplicateResourceException;
import com.financemanager.exception.InvalidOperationException;
import com.financemanager.exception.ResourceNotFoundException;
import com.financemanager.repository.CategoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for category-related operations
 */
@Slf4j
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public CategoryService(CategoryRepository categoryRepository, UserService userService) {
        this.categoryRepository = categoryRepository;
        this.userService = userService;
    }

    /**
     * Get all categories for current user (including default categories)
     */
    public List<CategoryResponse> getAllCategories() {
        log.debug("Fetching all categories for current user");
        User user = userService.getCurrentUserEntity();

        List<Category> categories = categoryRepository.findByUser(user);
        return categories.stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get categories by type for current user
     */
    public List<CategoryResponse> getCategoriesByType(CategoryType type) {
        log.debug("Fetching categories by type: {}", type);
        User user = userService.getCurrentUserEntity();

        List<Category> categories = categoryRepository.findByUserAndType(user, type);
        return categories.stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Create a custom category
     */
    public CategoryResponse createCategory(CategoryRequest request) {
        log.info("Creating category: {}", request.getName());
        User user = userService.getCurrentUserEntity();

        // Check if category already exists for this user
        if (categoryRepository.existsByUserAndName(user, request.getName())) {
            throw new DuplicateResourceException("Category with name " + request.getName() + " already exists");
        }

        Category category = Category.builder()
                .name(request.getName())
                .type(request.getType())
                .isCustom(true)
                .user(user)
                .build();

        Category savedCategory = categoryRepository.save(category);
        log.info("Category created successfully: {}", request.getName());

        return mapToCategoryResponse(savedCategory);
    }

    /**
     * Delete a category by name
     */
    public void deleteCategory(String categoryName) {
        log.info("Deleting category: {}", categoryName);
        User user = userService.getCurrentUserEntity();

        Category category = categoryRepository.findByUserAndName(user, categoryName)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryName));

        // Check if category is default - cannot delete
        if (!category.getIsCustom()) {
            throw new InvalidOperationException("Cannot delete default category: " + categoryName);
        }

        // Check if category has transactions - cannot delete
        if (!category.getTransactions().isEmpty()) {
            throw new InvalidOperationException("Cannot delete category with existing transactions");
        }

        categoryRepository.delete(category);
        log.info("Category deleted successfully: {}", categoryName);
    }

    /**
     * Get category by ID (with access control)
     */
    public CategoryResponse getCategoryById(Long categoryId) {
        log.debug("Fetching category by ID: {}", categoryId);
        User user = userService.getCurrentUserEntity();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

        // Verify category belongs to current user
        if (!category.getUser().getId().equals(user.getId())) {
            throw new com.financemanager.exception.UnauthorizedException("You don't have access to this category");
        }

        return mapToCategoryResponse(category);
    }

    /**
     * Get category entity by ID (internal use)
     */
    public Category getCategoryEntityById(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));
    }

    /**
     * Map Category entity to CategoryResponse DTO
     */
    private CategoryResponse mapToCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .type(category.getType())
                .isCustom(category.getIsCustom())
                .createdAt(category.getCreatedAt())
                .build();
    }
}
