package com.financemanager.controller;

import com.financemanager.dto.ApiResponse;
import com.financemanager.dto.CategoryRequest;
import com.financemanager.dto.CategoryResponse;
import com.financemanager.entity.CategoryType;
import com.financemanager.service.CategoryService;
import com.financemanager.util.ResponseUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for category operations
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
@PreAuthorize("hasRole('USER')")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Get all categories
     * GET /api/categories
     */
    @GetMapping
    public ResponseEntity<ApiResponse> getAllCategories() {
        log.info("Get all categories request");
        List<CategoryResponse> categories = categoryService.getAllCategories();
        return ResponseUtils.success(categories, "Categories retrieved successfully");
    }

    /**
     * Get categories by type
     * GET /api/categories?type=INCOME
     */
    @GetMapping(params = "type")
    public ResponseEntity<ApiResponse> getCategoriesByType(@RequestParam CategoryType type) {
        log.info("Get categories by type: {}", type);
        List<CategoryResponse> categories = categoryService.getCategoriesByType(type);
        return ResponseUtils.success(categories, "Categories retrieved successfully");
    }

    /**
     * Create a new category
     * POST /api/categories
     */
    @PostMapping
    public ResponseEntity<ApiResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        log.info("Create category request: {}", request.getName());
        CategoryResponse categoryResponse = categoryService.createCategory(request);
        return ResponseUtils.created(categoryResponse, "Category created successfully");
    }

    /**
     * Delete a category by name
     * DELETE /api/categories/{name}
     */
    @DeleteMapping("/{name}")
    public ResponseEntity<ApiResponse> deleteCategory(@PathVariable String name) {
        log.info("Delete category request: {}", name);
        categoryService.deleteCategory(name);
        return ResponseUtils.success("Category deleted successfully");
    }
}
