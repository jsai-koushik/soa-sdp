
package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.ProductDownloadResponse;
import com.klef.ms.sdp.dto.ProductRequest;
import com.klef.ms.sdp.dto.ProductResponse;
import com.klef.ms.sdp.service.ProductService;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Value("${server.port}")
    private String port;

    @GetMapping("/")
    public ResponseEntity<String> home() {
        return ResponseEntity.ok("Product Service Project");
    }

    // Identify which ProductService instance handles the request
    @GetMapping("/instance")
    public ResponseEntity<String> instance() {
        return ResponseEntity.ok(
            "Product Service running in port " + port
        );
    }

    @PostMapping("/add")
    public ResponseEntity<ProductResponse> addProduct(
            @RequestBody ProductRequest request) {
        return new ResponseEntity<>(
            productService.addProduct(request),
            HttpStatus.CREATED
        );
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<ProductResponse>> displayAllProducts() {
        return ResponseEntity.ok(productService.displayAllProducts());
    }

    @GetMapping("/displaybyid/{id}")
    public ResponseEntity<ProductResponse> displayProductById(
            @PathVariable Long id) {
        return ResponseEntity.ok(productService.displayProductById(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Long id) {
        return ResponseEntity.ok(productService.deleteProduct(id));
    }

    @GetMapping("/download/{productId}")
    public ResponseEntity<ProductDownloadResponse> getProductForDownload(
            @PathVariable Long productId) {
        return ResponseEntity.ok(
            productService.getProductForDownload(productId)
        );
    }
}
