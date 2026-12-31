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

    // get all categories from the database
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // get category by id, return null if not found
    public Category getById(int categoryId) {
        // search for the category
        Optional<Category> category = categoryRepository.findById(categoryId);

        // check if category was found
        if (category.isEmpty()) {
            return null;
        }

        return category.get();
    }

    // create a new category and return it
    public Category create(Category category) {
        // set id to 0 so it doesn't replace an existing category
        category.setCategoryId(0);

        // save to database
        return categoryRepository.save(category);
    }

    // update category and return it, return null if not found
    public Category update(int categoryId, Category category) {
        // get the category from the database
        Category existingCategory = getById(categoryId);

        // check if category was found
        if (existingCategory == null) {
            return null;
        }

        // set the new name and description
        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());

        // save to database
        return categoryRepository.save(existingCategory);
    }

    // delete category by id
    public void delete(int categoryId) {
        categoryRepository.deleteById(categoryId);
    }
}
