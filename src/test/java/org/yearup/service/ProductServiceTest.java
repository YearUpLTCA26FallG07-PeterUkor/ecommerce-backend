package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void search_withoutFilters_shouldReturnAllProducts() {
        // Arrange
        Product featured = new Product();
        featured.setFeatured(true);

        Product nonFeatured = new Product();
        nonFeatured.setFeatured(false);

        when(productRepository.findAll())
                .thenReturn(List.of(featured, nonFeatured));

        // Act
        List<Product> results = productService.search(null, null, null, null);

        // Assert
        assertEquals(2, results.size());
    }

    @Test
    void update_shouldUpdateProductStock() {
        // Arrange
        Product existing = new Product();
        existing.setProductId(1);
        existing.setStock(25);

        Product updated = new Product();
        updated.setStock(100);

        when(productRepository.findById(1))
                .thenReturn(Optional.of(existing));

        when(productRepository.save(existing))
                .thenReturn(existing);

        // Act
        Product result = productService.update(1, updated);

        // Assert
        assertEquals(100, result.getStock());
    }
}