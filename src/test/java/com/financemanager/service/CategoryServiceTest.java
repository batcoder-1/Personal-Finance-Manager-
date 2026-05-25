package com.financemanager.service;

import com.financemanager.dto.CategoryRequest;
import com.financemanager.entity.Category;
import com.financemanager.entity.CategoryType;
import com.financemanager.entity.User;
import com.financemanager.exception.DuplicateResourceException;
import com.financemanager.exception.InvalidOperationException;
import com.financemanager.exception.ResourceNotFoundException;
import com.financemanager.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private CategoryService categoryService;

    private User testUser;
    private Category testCategory;
    private CategoryRequest categoryRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("password")
                .fullName("Test User")
                .active(true)
                .build();

        testCategory = Category.builder()
                .id(1L)
                .name("Food")
                .type(CategoryType.EXPENSE)
                .isCustom(false)
                .user(testUser)
                .createdAt(LocalDateTime.now())
                .build();

        categoryRequest = CategoryRequest.builder()
                .name("Groceries")
                .type(CategoryType.EXPENSE)
                .build();
    }

    @Test
    void testGetAllCategoriesSuccess() {
        List<Category> categories = new ArrayList<>();
        categories.add(testCategory);

        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(categoryRepository.findByUser(testUser)).thenReturn(categories);

        var responses = categoryService.getAllCategories();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(categoryRepository, times(1)).findByUser(testUser);
    }

    @Test
    void testCreateCategorySuccess() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(categoryRepository.existsByUserAndName(testUser, categoryRequest.getName())).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(
                Category.builder()
                        .id(2L)
                        .name("Groceries")
                        .type(CategoryType.EXPENSE)
                        .isCustom(true)
                        .user(testUser)
                        .build()
        );

        var response = categoryService.createCategory(categoryRequest);

        assertNotNull(response);
        assertEquals("Groceries", response.getName());
        assertTrue(response.getIsCustom());
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    void testCreateCategoryDuplicate() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(categoryRepository.existsByUserAndName(testUser, categoryRequest.getName())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> categoryService.createCategory(categoryRequest));
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void testDeleteDefaultCategoryFails() {
        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(categoryRepository.findByUserAndName(testUser, "Food")).thenReturn(Optional.of(testCategory));

        assertThrows(InvalidOperationException.class, () -> categoryService.deleteCategory("Food"));
    }

    @Test
    void testDeleteCustomCategorySuccess() {
        Category customCategory = Category.builder()
                .id(2L)
                .name("CustomCat")
                .type(CategoryType.EXPENSE)
                .isCustom(true)
                .user(testUser)
                .transactions(new HashSet<>())
                .build();

        when(userService.getCurrentUserEntity()).thenReturn(testUser);
        when(categoryRepository.findByUserAndName(testUser, "CustomCat")).thenReturn(Optional.of(customCategory));

        categoryService.deleteCategory("CustomCat");

        verify(categoryRepository, times(1)).delete(customCategory);
    }

    @Test
    void testGetCategoryByIdNotFound() {
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryById(1L));
    }
}
