package com.example.crudapi;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ConcurrentHashMap<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    // GET: Get all products
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(new ArrayList<>(products.values()));
    }

    // GET: Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Product product = products.get(id);

        if (product == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(product);
    }

    // POST: Create product
    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody ProductRequest request) {

        if (!isValid(request)) {
            return ResponseEntity.badRequest()
                    .body("Product name is required and price must be non-negative.");
        }

        Long id = idGenerator.incrementAndGet();

        Product product = new Product(id, request.name().trim(), request.price());
        products.put(id, product);

        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    // PUT: Update product
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest request) {

        if (!products.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }

        if (!isValid(request)) {
            return ResponseEntity.badRequest()
                    .body("Product name is required and price must be non-negative.");
        }

        Product updatedProduct =
                new Product(id, request.name().trim(), request.price());

        products.put(id, updatedProduct);

        return ResponseEntity.ok(updatedProduct);
    }

    // DELETE: Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        Product removed = products.remove(id);

        if (removed == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Validate product details
    private boolean isValid(ProductRequest request) {
        return request != null
                && request.name() != null
                && !request.name().isBlank()
                && Double.isFinite(request.price())
                && request.price() >= 0;
    }
}