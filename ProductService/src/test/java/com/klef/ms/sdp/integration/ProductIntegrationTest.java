
package com.klef.ms.sdp.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.klef.ms.sdp.repository.ProductRepository;
import com.klef.ms.sdp.entity.Product;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@AutoConfigureMockMvc
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    // 1. CREATE PRODUCT
    @Test
    void testCreateProduct() throws Exception {

        String productJson = """
                {
                    "name": "Integration Laptop",
                    "type": "Electronics",
                    "price": 55000.0,
                    "downloadUrl": "https://example.com/laptop"
                }
                """;

        mockMvc.perform(post("/product/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(productJson))
                .andExpect(status().isCreated());

        assertTrue(
                productRepository.findAll().stream()
                .anyMatch(product ->
                    product.getName().equals("Integration Laptop"))
        );
    }

    // 2. GET ALL PRODUCTS
    @Test
    void testDisplayAllProducts() throws Exception {

        mockMvc.perform(get("/product/displayall"))
                .andExpect(status().isOk());
    }

    // 3. GET PRODUCT BY ID
    @Test
    void testDisplayProductById() throws Exception {

        Product product = new Product(
                null,
                "Test Mobile",
                "Electronics",
                25000.0,
                "https://example.com/mobile"
        );

        Product savedProduct = productRepository.save(product);

        mockMvc.perform(get("/product/displaybyid/"
                + savedProduct.getProductId()))
                .andExpect(status().isOk());
    }

    // 4. UPDATE PRODUCT
    @Test
    void testUpdateProduct() throws Exception {

        Product product = new Product(
                null,
                "Old Laptop",
                "Electronics",
                40000.0,
                "https://example.com/old"
        );

        Product savedProduct = productRepository.save(product);

        String updatedJson = """
                {
                    "name": "Updated Laptop",
                    "type": "Electronics",
                    "price": 60000.0,
                    "downloadUrl": "https://example.com/updated"
                }
                """;

        mockMvc.perform(put("/product/update/"
                + savedProduct.getProductId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedJson))
                .andExpect(status().isOk());
    }

    // 5. DELETE PRODUCT
    @Test
    void testDeleteProduct() throws Exception {

        Product product = new Product(
                null,
                "Delete Laptop",
                "Electronics",
                30000.0,
                "https://example.com/delete"
        );

        Product savedProduct = productRepository.save(product);

        mockMvc.perform(delete("/product/delete/"
                + savedProduct.getProductId()))
                .andExpect(status().isOk());

        assertTrue(
                productRepository.findById(
                    savedProduct.getProductId()).isEmpty()
        );
    }

    // 6. DATABASE CONNECTION TEST
    @Test
    void testDatabaseConnection() {

        long count = productRepository.count();

        assertTrue(count >= 0);
    }
}
