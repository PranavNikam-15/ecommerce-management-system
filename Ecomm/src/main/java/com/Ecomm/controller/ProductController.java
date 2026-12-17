package com.Ecomm.controller;

import com.Ecomm.dto.product.ProductRequestDTO;
import com.Ecomm.dto.product.ProductResponseDTO;
import com.Ecomm.service.ProductService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // Create Product
    @PostMapping
    public ResponseEntity<ProductResponseDTO> createProduct(
            @Valid @RequestBody ProductRequestDTO request) {

        ProductResponseDTO response =
            productService.createProduct(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get Product By ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> getProductById(
            @PathVariable Long id) {

        ProductResponseDTO response =
            productService.getProductById(id);

        return ResponseEntity.ok(response);
    }

    // Get All Products
    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {

        List<ProductResponseDTO> response =
            productService.getAllProducts();

        return ResponseEntity.ok(response);
    }

    // Update Product
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO request) {

        ProductResponseDTO response =
            productService.updateProduct(id, request);

        return ResponseEntity.ok(response);
    }
}