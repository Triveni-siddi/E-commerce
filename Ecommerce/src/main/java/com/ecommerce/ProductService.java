package com.ecommerce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    private final ReentrantLock lock = new ReentrantLock();

    public void addProduct(String name, String description, Double price, Integer stock) {
        lock.lock();
        try {
            Product product = new Product(name, description, price, stock);
            productRepository.save(product);
            auditLogRepository.save(new AuditLog(null, "ADD_PRODUCT", "Product " + product.getId() + " added"));
        } finally {
            lock.unlock();
        }
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public boolean reserveStock(Long productId, Integer quantity, Long userId) {
        lock.lock();
        try {
            Product product = getProductById(productId);
            if (product != null && product.getAvailableStock() >= quantity) {
                product.setReservedStock(product.getReservedStock() + quantity);
                productRepository.save(product);
                auditLogRepository.save(new AuditLog(userId, "RESERVE_STOCK", "Product " + productId + " qty " + quantity));
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    public void releaseStock(Long productId, Integer quantity, Long userId) {
        lock.lock();
        try {
            Product product = getProductById(productId);
            if (product != null) {
                product.setReservedStock(Math.max(0, product.getReservedStock() - quantity));
                productRepository.save(product);
                auditLogRepository.save(new AuditLog(userId, "RELEASE_STOCK", "Product " + productId + " qty " + quantity));
            }
        } finally {
            lock.unlock();
        }
    }

    public void updateStock(Long productId, Integer newStock) {
        lock.lock();
        try {
            Product product = getProductById(productId);
            if (product != null) {
                product.setStock(newStock);
                productRepository.save(product);
                auditLogRepository.save(new AuditLog(null, "UPDATE_STOCK", "Product " + productId + " stock to " + newStock));
            }
        } finally {
            lock.unlock();
        }
    }

    public List<Product> getLowStockProducts() {
        return productRepository.findAll().stream()
                .filter(p -> p.getAvailableStock() < 5)
                .toList();
    }
}