package com.example.demo.controller;

import com.example.demo.dto.ProductResponse;
import com.example.demo.dto.StockUpdateRequest;
import com.example.demo.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final ProductService productService;

    public InventoryController(ProductService productService) {
        this.productService = productService;
    }

    @PatchMapping("/{id}/increase")
    public ResponseEntity<ProductResponse> increaseStock(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest request) {

        ProductResponse response =
                productService.increaseStock(id, request.getQuantity());

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/decrease")
    public ResponseEntity<ProductResponse> decreaseStock(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateRequest request) {

        ProductResponse response =
                productService.decreaseStock(id, request.getQuantity());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductResponse>> getLowStockProducts() {

        List<ProductResponse> products =
                productService.getLowStockProducts();

        return ResponseEntity.ok(products);
    }
}