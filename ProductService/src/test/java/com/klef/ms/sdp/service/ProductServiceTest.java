
package com.klef.ms.sdp.service;

import com.klef.ms.sdp.entity.Product;
import com.klef.ms.sdp.dto.ProductRequest;
import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.dto.ProductDownloadResponse;
import com.klef.ms.sdp.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductServiceImpl productService;

    // Test Add Product
    @Test
    public void testAddProduct() {

        ProductRequest request = new ProductRequest();

        request.setName("Laptop");
        request.setType("Electronics");
        request.setPrice(50000.0);
        request.setDownloadUrl("https://example.com/laptop");

        Product savedProduct = new Product();

        savedProduct.setProductId(1L);
        savedProduct.setName("Laptop");
        savedProduct.setType("Electronics");
        savedProduct.setPrice(50000.0);
        savedProduct.setDownloadUrl("https://example.com/laptop");

        when(repository.save(any(Product.class)))
                .thenReturn(savedProduct);

        ProductResponse response =
                productService.addProduct(request);

        assertNotNull(response);
        assertEquals(1L, response.getProductId());
        assertEquals("Laptop", response.getName());
        assertEquals("Electronics", response.getType());
        assertEquals(50000.0, response.getPrice());

        verify(repository, times(1)).save(any(Product.class));
    }

    // Test Display All Products
    @Test
    public void testDisplayAllProducts() {

        Product p1 = new Product();
        p1.setProductId(1L);
        p1.setName("Laptop");
        p1.setType("Electronics");
        p1.setPrice(50000.0);

        Product p2 = new Product();
        p2.setProductId(2L);
        p2.setName("Mobile");
        p2.setType("Electronics");
        p2.setPrice(20000.0);

        when(repository.findAll())
                .thenReturn(Arrays.asList(p1, p2));

        List<ProductResponse> response =
                productService.displayAllProducts();

        assertEquals(2, response.size());
        assertEquals("Laptop", response.get(0).getName());
        assertEquals("Mobile", response.get(1).getName());

        verify(repository).findAll();
    }

    // Test Display All Products - Empty
    @Test
    public void testDisplayAllProductsEmpty() {

        when(repository.findAll())
                .thenReturn(Collections.emptyList());

        List<ProductResponse> response =
                productService.displayAllProducts();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    // Test Display Product By ID
    @Test
    public void testDisplayProductById() {

        Long id = 1L;

        Product product = new Product();

        product.setProductId(id);
        product.setName("Laptop");
        product.setType("Electronics");
        product.setPrice(50000.0);

        when(repository.findById(id))
                .thenReturn(Optional.of(product));

        ProductResponse response =
                productService.displayProductById(id);

        assertNotNull(response);
        assertEquals(id, response.getProductId());
        assertEquals("Laptop", response.getName());
        assertEquals("Electronics", response.getType());

        verify(repository).findById(id);
    }

    // Test Display Product By ID - Not Found
    @Test
    public void testDisplayProductByIdNotFound() {

        Long id = 100L;

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(RuntimeException.class, () ->
                    productService.displayProductById(id)
                );

        assertEquals(
            "Product not found with id : 100",
            exception.getMessage()
        );
    }

    // Test Update Product
    @Test
    public void testUpdateProduct() {

        Long id = 1L;

        Product existingProduct = new Product();

        existingProduct.setProductId(id);
        existingProduct.setName("Old Laptop");
        existingProduct.setType("Electronics");
        existingProduct.setPrice(40000.0);

        ProductRequest request = new ProductRequest();

        request.setName("New Laptop");
        request.setType("Electronics");
        request.setPrice(60000.0);
        request.setDownloadUrl("https://example.com/new-laptop");

        when(repository.findById(id))
                .thenReturn(Optional.of(existingProduct));

        when(repository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response =
                productService.updateProduct(id, request);

        assertNotNull(response);
        assertEquals("New Laptop", response.getName());
        assertEquals(60000.0, response.getPrice());

        verify(repository).findById(id);
        verify(repository).save(existingProduct);
    }

    // Test Update Product - Not Found
    @Test
    public void testUpdateProductNotFound() {

        Long id = 100L;

        ProductRequest request = new ProductRequest();

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(RuntimeException.class, () ->
                    productService.updateProduct(id, request)
                );

        assertEquals(
            "Product not found with id : 100",
            exception.getMessage()
        );

        verify(repository, never()).save(any(Product.class));
    }

    // Test Delete Product
    @Test
    public void testDeleteProduct() {

        Long id = 1L;

        Product product = new Product();
        product.setProductId(id);
        product.setName("Laptop");

        when(repository.findById(id))
                .thenReturn(Optional.of(product));

        String response =
                productService.deleteProduct(id);

        assertEquals("Product deleted successfully", response);

        verify(repository).findById(id);
        verify(repository).delete(product);
    }

    // Test Delete Product - Not Found
    @Test
    public void testDeleteProductNotFound() {

        Long id = 100L;

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(RuntimeException.class, () ->
                    productService.deleteProduct(id)
                );

        assertEquals(
            "Product not found with id : 100",
            exception.getMessage()
        );

        verify(repository, never()).delete(any(Product.class));
    }

    // Test Product Download
    @Test
    public void testGetProductForDownload() {

        Long id = 1L;

        Product product = new Product();

        product.setProductId(id);
        product.setName("Java Course");
        product.setDownloadUrl("https://example.com/java-course");

        when(repository.findById(id))
                .thenReturn(Optional.of(product));

        ProductDownloadResponse response =
                productService.getProductForDownload(id);

        assertNotNull(response);
        assertEquals(id, response.getProductId());
        assertEquals("Java Course", response.getName());
        assertEquals(
            "https://example.com/java-course",
            response.getDownloadUrl()
        );

        verify(repository).findById(id);
    }

    // Test Product Download - Not Found
    @Test
    public void testGetProductForDownloadNotFound() {

        Long id = 100L;

        when(repository.findById(id))
                .thenReturn(Optional.empty());

        RuntimeException exception =
                assertThrows(RuntimeException.class, () ->
                    productService.getProductForDownload(id)
                );

        assertEquals(
            "Product not found with id : 100",
            exception.getMessage()
        );
    }
}
