package org.yearup.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Category;
import org.yearup.models.Product;
import org.yearup.service.CategoryService;
import org.yearup.service.ProductService;

import java.util.List;

// handles requests to http://localhost:8080/categories
@RestController
@RequestMapping("categories")
@CrossOrigin
public class CategoriesController
{
    private CategoryService categoryService;
    private ProductService productService;

    // spring passes in both services when the app starts
    @Autowired
    public CategoriesController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    // return all categories
    @GetMapping
    public List<Category> getAll() {
        return categoryService.getAllCategories();
    }

    // return one category by id, 404 if not found
    @GetMapping("{id}")
    public ResponseEntity<Category> getById(@PathVariable int id) {
        Category category = categoryService.getById(id);

        // service returns null when the category does not exist
        if (category == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(category);
    }

    // the url to return all products in category 1 would look like this
    // https://localhost:8080/categories/1/products
    @GetMapping("{categoryId}/products")
    public List<Product> getProductsById(@PathVariable int categoryId) {
        // products come from the product service, not the category service
        return productService.listByCategoryId(categoryId);
    }

    // add a new category and return it with status 201, admin only
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> addCategory(@RequestBody Category category) {
        // save the category, the database gives it an id
        Category newCategory = categoryService.create(category);

        return ResponseEntity.status(HttpStatus.CREATED).body(newCategory);
    }

    // update a category and return it, 404 if not found, admin only
    @PutMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> updateCategory(@PathVariable int id, @RequestBody Category category) {
        Category updatedCategory = categoryService.update(id, category);

        // service returns null when there is nothing to update
        if (updatedCategory == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedCategory);
    }

    // delete a category and return status 204, 404 if not found, admin only
    @DeleteMapping("{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable int id) {
        // check that the category exists before deleting it
        if (categoryService.getById(id) == null) {
            return ResponseEntity.notFound().build();
        }

        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
