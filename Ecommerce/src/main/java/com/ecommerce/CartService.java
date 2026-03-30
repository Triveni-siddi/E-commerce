package com.ecommerce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CartService {

    @Autowired
    private ProductService productService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    private final Map<Long, Map<Long, Integer>> carts = new ConcurrentHashMap<>(); // userId -> productId -> quantity

    public void addToCart(Long userId, Long productId, Integer quantity) {
        if (productService.reserveStock(productId, quantity, userId)) {
            carts.computeIfAbsent(userId, k -> new HashMap<>())
                 .merge(productId, quantity, Integer::sum);
            auditLogRepository.save(new AuditLog(userId, "ADD_TO_CART", "Product " + productId + " qty " + quantity));
        } else {
            System.out.println("Not enough stock");
        }
    }

    public void removeFromCart(Long userId, Long productId, Integer quantity) {
        Map<Long, Integer> cart = carts.get(userId);
        if (cart != null) {
            Integer current = cart.get(productId);
            if (current != null) {
                int toRemove = Math.min(quantity, current);
                cart.put(productId, current - toRemove);
                if (cart.get(productId) <= 0) {
                    cart.remove(productId);
                }
                productService.releaseStock(productId, toRemove, userId);
                auditLogRepository.save(new AuditLog(userId, "REMOVE_FROM_CART", "Product " + productId + " qty " + toRemove));
            }
        }
    }

    public Map<Long, Integer> getCart(Long userId) {
        return carts.getOrDefault(userId, new HashMap<>());
    }

    public void clearCart(Long userId) {
        Map<Long, Integer> cart = carts.remove(userId);
        if (cart != null) {
            cart.forEach((productId, qty) -> productService.releaseStock(productId, qty, userId));
        }
    }

    public Double calculateTotal(Long userId, String couponCode) {
        Map<Long, Integer> cart = getCart(userId);
        double total = 0;
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Product p = productService.getProductById(entry.getKey());
            if (p != null) {
                total += p.getPrice() * entry.getValue();
            }
        }
        // apply discounts
        if (total > 1000) {
            total *= 0.9; // 10% off
        }
        boolean hasQuantityDiscount = cart.values().stream().anyMatch(q -> q > 3);
        if (hasQuantityDiscount) {
            total *= 0.95; // extra 5%
        }
        // coupon
        if (couponCode != null && couponCode.equals("SAVE10")) {
            total *= 0.9;
        } else if (couponCode != null && couponCode.equals("FLAT200")) {
            total -= 200;
        }
        return total;
    }
}