
package com.libtrack.backend.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.libtrack.backend.dto.request.CreateCategoryRequest;
import com.libtrack.backend.dto.request.UpdateCategoryRequest;
import com.libtrack.backend.entity.Category;
import com.libtrack.backend.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(
            CategoryRepository categoryRepository) {

        this.categoryRepository = categoryRepository;
    }

    // Retrieve all categories
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {

        return categoryRepository.findAll(
                Sort.by("name").ascending()
                    .and(Sort.by("id").ascending())
        );
    }

    // Retrieve category by ID
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Category not found with ID: " + id
                        )
                );
    }

    // Create a category
    @Transactional
    public Category createCategory(
            CreateCategoryRequest request) {

        String name = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A category with this name already exists"
            );
        }

        Category category = new Category();

        category.setName(name);

        category.setDescription(
                normalizeDescription(request.getDescription())
        );

        return saveCategory(category);
    }

    // Update an existing category
    @Transactional
    public Category updateCategory(
            Long id,
            UpdateCategoryRequest request) {

        Category category = getCategoryById(id);

        String name = request.getName().trim();

        if (categoryRepository
                .existsByNameIgnoreCaseAndIdNot(name, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A category with this name already exists"
            );
        }

        category.setName(name);

        category.setDescription(
                normalizeDescription(request.getDescription())
        );

        return saveCategory(category);
    }

    // Delete an existing category
    
    @Transactional
    public void deleteCategory(Long id) {

    Category category = getCategoryById(id);

    try {

        categoryRepository.delete(category);

        categoryRepository.flush();

    } catch (DataIntegrityViolationException exception) {

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete a category that is linked to books",
                exception
        );
    }
    }


    // Save and handle database constraint conflicts
    private Category saveCategory(Category category) {

        try {

            return categoryRepository.saveAndFlush(category);

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category violates a database constraint",
                    exception
            );
        }
    }

    // Normalize optional description
    private String normalizeDescription(String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }
}
