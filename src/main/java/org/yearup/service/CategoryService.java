package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Category;
import org.yearup.repository.CategoryRepository;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // return every category in the database
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // return the category with the given id, returns null if not found
    public Category getById(int categoryId) {
        Optional<Category> category = categoryRepository.findById(categoryId);

        if (category.isEmpty()) {
            return null;
        }

        return category.get();
    }

    // save a new category and return it with its new id
    public Category create(Category category) {
        // set id to 0 so it is saved as new and doesn't replace an existing category
        category.setCategoryId(0);

        return categoryRepository.save(category);
    }

    // update an existing category and return it, returns null if not found
    public Category update(int categoryId, Category category) {
        Category existingCategory = getById(categoryId);

        if (existingCategory == null) {
            return null;
        }

        // copy the new values into the existing category
        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());

        return categoryRepository.save(existingCategory);
    }

    // delete the category with the given id
    public void delete(int categoryId) {
        categoryRepository.deleteById(categoryId);
    }
}
