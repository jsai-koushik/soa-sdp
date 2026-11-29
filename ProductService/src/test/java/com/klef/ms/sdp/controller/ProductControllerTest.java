
package com.klef.ms.sdp.controller;

import java.util.Arrays;
import java.util.List;

import com.klef.ms.sdp.dto.ProductDownloadResponse;
import com.klef.ms.sdp.dto.ProductRequest;
import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.service.ProductService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    // Test Home
    @Test
    public void testHome() {

        ResponseEntity<String> response =
                productController.home();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Product Service Project", response.getBody());
    }

    // Test Instance
    @Test
    public void testInstance() {

        ReflectionTestUtils.setField(
            productController, "port", "8002"
        );

        ResponseEntity<String> response =
                productController.instance();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
            "Product Service running in port 8002",
            response.getBody()
        );
    }

    // Test Add Product
    @Test
    public void testAddProduct() {

        ProductRequest request = mock(ProductRequest.class);
        ProductResponse product = mock(ProductResponse.class);

        when(productService.addProduct(request))
                .thenReturn(product);

        ResponseEntity<ProductResponse> response =
                productController.addProduct(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(product, response.getBody());

        verify(productService, times(1)).addProduct(request);
    }

    // Test Display All Products
    @Test
    public void testDisplayAllProducts() {

        ProductResponse p1 = mock(ProductResponse.class);
        ProductResponse p2 = mock(ProductResponse.class);

        List<ProductResponse> products =
                Arrays.asList(p1, p2);

        when(productService.displayAllProducts())
                .thenReturn(products);

        ResponseEntity<List<ProductResponse>> response =
                productController.displayAllProducts();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());

        verify(productService).displayAllProducts();
    }

    // Test Display Product By ID
    @Test
    public void testDisplayProductById() {

        Long id = 1L;

        ProductResponse product = mock(ProductResponse.class);

        when(productService.displayProductById(id))
                .thenReturn(product);

        ResponseEntity<ProductResponse> response =
                productController.displayProductById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(product, response.getBody());

        verify(productService).displayProductById(id);
    }

    // Test Update Product
    @Test
    public void testUpdateProduct() {

        Long id = 1L;

        ProductRequest request = mock(ProductRequest.class);
        ProductResponse product = mock(ProductResponse.class);

        when(productService.updateProduct(id, request))
                .thenReturn(product);

        ResponseEntity<ProductResponse> response =
                productController.updateProduct(id, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(product, response.getBody());

        verify(productService).updateProduct(id, request);
    }

    // Test Delete Product
    @Test
    public void testDeleteProduct() {

        Long id = 1L;

        String message = "Product Deleted Successfully";

        when(productService.deleteProduct(id))
                .thenReturn(message);

        ResponseEntity<String> response =
                productController.deleteProduct(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(message, response.getBody());

        verify(productService).deleteProduct(id);
    }

    // Test Product Download
    @Test
    public void testProductDownload() {

        Long productId = 1L;

        ProductDownloadResponse downloadResponse =
                mock(ProductDownloadResponse.class);

        when(productService.getProductForDownload(productId))
                .thenReturn(downloadResponse);

        ResponseEntity<ProductDownloadResponse> response =
                productController.getProductForDownload(productId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(downloadResponse, response.getBody());

        verify(productService).getProductForDownload(productId);
    }
}
