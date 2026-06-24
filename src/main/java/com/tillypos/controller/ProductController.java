package com.tillypos.controller;

import com.tillypos.model.dto.ProductRequest;
import com.tillypos.model.dto.ProductResponse;
import com.tillypos.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("")
    public ResponseEntity<List<ProductResponse>> listProducts(
            @RequestParam(required = false) Long categoryId) {
        List<ProductResponse> products;
        if (categoryId != null) {
            products = productService.listActiveProductsByCategory(categoryId);
        } else {
            products = productService.listActiveProducts();
        }
        return ResponseEntity.ok(products);
    }

    @PostMapping("")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ProductResponse> addProduct(@RequestBody @Valid ProductRequest request) {
        ProductResponse response = productService.addProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ProductResponse> editProduct(@PathVariable Long id,
                                                       @RequestBody @Valid ProductRequest request) {
        return ResponseEntity.ok(productService.editProduct(id, request));
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> deactivateProduct(@PathVariable Long id) {
        productService.deactivateProduct(id);
        return ResponseEntity.noContent().build();
    }
}
