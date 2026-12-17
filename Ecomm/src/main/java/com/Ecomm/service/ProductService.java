package com.Ecomm.service;

import com.Ecomm.dto.product.ProductRequestDTO;
import com.Ecomm.dto.product.ProductResponseDTO;
import com.Ecomm.exception.ResourceNotFoundException;
import com.Ecomm.model.Product;
import com.Ecomm.repo.ProductRepo;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepo productRepo;


    // Create Product
    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {

        Product product = new Product();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());

        Product savedProduct = productRepo.save(product);

        return mapToResponseDTO(savedProduct);
    }

    // Get product By ID
    @Transactional(readOnly = true)
    public ProductResponseDTO getProductById(Long productId) {

        Product product = productRepo.findById(productId)
            .orElseThrow(() ->
                new ResourceNotFoundException("Product Not Found!")
            );

        return mapToResponseDTO(product);
    }

    // Get All Products
    @Transactional(readOnly = true)
    public List<ProductResponseDTO> getAllProducts() {

        List<Product> products = productRepo.findAll();
        List<ProductResponseDTO> responses = new ArrayList<>();

        for (Product product : products) {
            responses.add(mapToResponseDTO(product));
        }

        return responses;
    }

    // Update Product
    @Transactional
    public ProductResponseDTO updateProduct(
            Long productId, ProductRequestDTO request) {

        Product product = productRepo.findById(productId)
            .orElseThrow(
                () -> new ResourceNotFoundException("Product Not Found!")
            );

        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());

        Product updatedProduct = productRepo.save(product);
        return mapToResponseDTO(updatedProduct);
    }

    private ProductResponseDTO mapToResponseDTO(Product product) {
        ProductResponseDTO response = new ProductResponseDTO();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setCategory(product.getCategory());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStock(product.getStock());
        response.setCreatedAt(product.getCreatedAt());

        return response;
    }
}