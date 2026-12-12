package com.example.product.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.example.product.domain.Product;
import com.example.product.repository.ProductRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ProductControllerTests {

    private ProductRepository productRepository;
    private ProductController productController;

    @BeforeEach
    void setUp() {
        productRepository = Mockito.mock(ProductRepository.class);
        productController = new ProductController(productRepository);
    }

    @Test
    @DisplayName("getAllProducts returns all products from repository")
    void getAllProductsReturnsAllProductsFromRepository() {
        List<Product> products = List.of(new Product(1L, "Example product"));
        Mockito.when(productRepository.findAll()).thenReturn(products);

        assertEquals(products, productController.getAllProducts());
    }

    @Test
    @DisplayName("addProduct saves product and returns it")
    void addProductSavesProductAndReturnsIt() {
        Product savedProduct = new Product(1L, "Example product");
        Mockito.when(productRepository.save(Mockito.any(Product.class))).thenReturn(savedProduct);

        ResponseEntity<Object> response = productController.addProduct(new CreateProductRequest("Example product"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(savedProduct, response.getBody());
        ArgumentCaptor<Product> savedProductCaptor = ArgumentCaptor.forClass(Product.class);
        Mockito.verify(productRepository).save(savedProductCaptor.capture());
        assertEquals("Example product", savedProductCaptor.getValue().getName());
    }

    @Test
    @DisplayName("addProduct rejects blank name without saving")
    void addProductRejectsBlankNameWithoutSaving() {
        ResponseEntity<Object> response = productController.addProduct(new CreateProductRequest(""));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("message", "Name is required"), response.getBody());
        Mockito.verifyNoInteractions(productRepository);
    }

    @Test
    @DisplayName("delete product deletes it from repository")
    void deleteProductDeletesItFromRepository() {
        Mockito.when(productRepository.existsById(1L)).thenReturn(true);
        ResponseEntity<Void> response = productController.deleteProduct(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        Mockito.verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete product returns not found for non-existing product")
    void deleteProductReturnsNotFoundForNonExistingProduct() {
        Mockito.when(productRepository.existsById(999L)).thenReturn(false);
        ResponseEntity<Void> response = productController.deleteProduct(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Product not found", response.getHeaders().getFirst("message"));
    }
}
