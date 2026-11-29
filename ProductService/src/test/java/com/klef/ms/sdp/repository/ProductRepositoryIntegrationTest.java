
package com.klef.ms.sdp.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.klef.ms.sdp.entity.Product;

@DataJpaTest
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@ActiveProfiles("test")
@Transactional
class ProductRepositoryIntegrationTest {

    @Autowired
    private ProductRepository repo;

    // 1. Test saving product

    @Test
    void testSaveProduct() {

        Product product = new Product();

        product.setName("Laptop");
        product.setType("Electronics");
        product.setPrice(50000.0);
        product.setDownloadUrl("https://example.com/laptop");

        Product savedProduct = repo.saveAndFlush(product);

        assertNotNull(savedProduct.getProductId());
        assertEquals("Laptop", savedProduct.getName());
        assertEquals("Electronics", savedProduct.getType());

        System.out.println("Product saved successfully");
    }

    // 2. Test retrieving product by ID

    @Test
    void testFindProductById() {

        Product product = new Product();

        product.setName("Mobile");
        product.setType("Electronics");
        product.setPrice(20000.0);
        product.setDownloadUrl("https://example.com/mobile");

        Product savedProduct = repo.saveAndFlush(product);

        Optional<Product> result =
                repo.findById(savedProduct.getProductId());

        assertTrue(result.isPresent());
        assertEquals("Mobile", result.get().getName());

        System.out.println("Product retrieved by ID successfully");
    }

    // 3. Test retrieving all products

    @Test
    void testFindAllProducts() {

        Product product = new Product();

        product.setName("Java Course");
        product.setType("Course");
        product.setPrice(999.0);
        product.setDownloadUrl("https://example.com/java");

        repo.saveAndFlush(product);

        List<Product> products = repo.findAll();

        assertFalse(products.isEmpty());

        System.out.println("All products retrieved successfully");
    }

    // 4. Test checking nonexistent product

    @Test
    void testFindInvalidProduct() {

        Optional<Product> result =
                repo.findById(99999L);

        assertTrue(result.isEmpty());

        System.out.println("Invalid product correctly not found");
    }

    // 5. Test updating product

    @Test
    void testUpdateProduct() {

        Product product = new Product();

        product.setName("Old Laptop");
        product.setType("Electronics");
        product.setPrice(40000.0);
        product.setDownloadUrl("https://example.com/old");

        Product savedProduct = repo.saveAndFlush(product);

        savedProduct.setName("Updated Laptop");
        savedProduct.setPrice(60000.0);

        Product updatedProduct = repo.saveAndFlush(savedProduct);

        assertEquals("Updated Laptop", updatedProduct.getName());
        assertEquals(60000.0, updatedProduct.getPrice());

        System.out.println("Product updated successfully");
    }

    // 6. Test deleting product

    @Test
    void testDeleteProduct() {

        Product product = new Product();

        product.setName("Delete Test");
        product.setType("Software");
        product.setPrice(1000.0);
        product.setDownloadUrl("https://example.com/delete");

        Product savedProduct = repo.saveAndFlush(product);

        Long id = savedProduct.getProductId();

        repo.deleteById(id);
        repo.flush();

        Optional<Product> result = repo.findById(id);

        assertTrue(result.isEmpty());

        System.out.println("Product deleted successfully");
    }
}
