package com.portfolio.inventoryservice.controller;

import com.portfolio.inventoryservice.dto.StockUpdateRequest;
import com.portfolio.inventoryservice.model.Product;
import com.portfolio.inventoryservice.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Product & stock management APIs")
public class ProductController {

    private final InventoryService inventoryService;

    @GetMapping
    @Operation(summary = "List all products with current stock")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(inventoryService.getAllProducts());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single product")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getProduct(id));
    }

    @PostMapping
    @Operation(summary = "Add a new product")
    public ResponseEntity<Product> addProduct(@RequestBody Product product) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.addProduct(product));
    }

    @PutMapping("/{id}/stock")
    @Operation(summary = "Manually update stock quantity for a product")
    public ResponseEntity<Product> updateStock(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.updateStock(id, request.getQuantity()));
    }
}
