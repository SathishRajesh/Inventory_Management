package com.example.demo.service;

import com.example.demo.dto.ProductRequest;
import com.example.demo.dto.ProductResponse;
import com.example.demo.entity.Product;
import com.example.demo.exception.DuplicateProductException;
import com.example.demo.exception.InvalidStockOperationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final int LOW_STOCK_THRESHOLD = 5;

    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }


    @Transactional
    public ProductResponse addProduct(ProductRequest request) {
        if (productRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateProductException(
                    "A product with name '" + request.getName() + "' already exists");
        }

        if (request.getPrice() == null || request.getPrice() <= 0) {
            throw new InvalidStockOperationException("Product price must be greater than zero");
        }
        if (request.getQuantity() == null || request.getQuantity() < 0) {
            throw new InvalidStockOperationException("Initial quantity cannot be negative");
        }

        Product product = new Product(
                request.getName(),
                request.getCategory(),
                request.getPrice(),
                request.getQuantity()
        );

        Product saved = productRepository.save(product);
        return mapToResponse(saved);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProductOrThrow(id);

        if (!product.getName().equalsIgnoreCase(request.getName())) {
            boolean nameTaken = productRepository.findByNameIgnoreCase(request.getName())
                    .map(existing -> !existing.getId().equals(id))
                    .orElse(false);
            if (nameTaken) {
                throw new DuplicateProductException(
                        "A product with name '" + request.getName() + "' already exists");
            }
        }

        if (request.getPrice() == null || request.getPrice() <= 0) {
            throw new InvalidStockOperationException("Product price must be greater than zero");
        }
        if (request.getQuantity() == null || request.getQuantity() < 0) {
            throw new InvalidStockOperationException("Quantity cannot be negative");
        }

        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());

        Product updated = productRepository.save(product);
        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProductOrThrow(id);
        productRepository.delete(product);
    }


    @Transactional
    public ProductResponse increaseStock(Long id, Integer amount) {
        if (amount == null || amount <= 0) {
            throw new InvalidStockOperationException("Increase amount must be greater than zero");
        }

        Product product = findProductOrThrow(id);
        product.setQuantity(product.getQuantity() + amount);

        Product updated = productRepository.save(product);
        return mapToResponse(updated);
    }

    @Transactional
    public ProductResponse decreaseStock(Long id, Integer amount) {
        if (amount == null || amount <= 0) {
            throw new InvalidStockOperationException("Decrease amount must be greater than zero");
        }

        Product product = findProductOrThrow(id);
        int newQuantity = product.getQuantity() - amount;

        if (newQuantity < 0) {
            throw new InvalidStockOperationException(
                    "Insufficient stock. Current quantity is " + product.getQuantity() +
                            ", cannot decrease by " + amount);
        }

        product.setQuantity(newQuantity);
        Product updated = productRepository.save(product);
        return mapToResponse(updated);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts() {
        return productRepository.findLowStockProducts(LOW_STOCK_THRESHOLD).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id));
    }

    private ProductResponse mapToResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setCategory(product.getCategory());
        response.setPrice(product.getPrice());
        response.setQuantity(product.getQuantity());
        response.setStockStatus(product.getQuantity() < LOW_STOCK_THRESHOLD ? "LOW_STOCK" : "IN_STOCK");
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());
        return response;
    }
}