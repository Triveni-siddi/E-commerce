package com.ecommerce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    public void placeOrder(Long userId, String couponCode) {
        Map<Long, Integer> cart = cartService.getCart(userId);
        if (cart.isEmpty()) {
            System.out.println("Cart is empty");
            return;
        }
        List<OrderItem> items = new ArrayList<>();
        double total = 0;
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Product p = productService.getProductById(entry.getKey());
            if (p != null) {
                items.add(new OrderItem(entry.getKey(), entry.getValue(), p.getPrice()));
                total += p.getPrice() * entry.getValue();
            }
        }
        // apply discounts
        double discount = 0;
        if (total > 1000) {
            discount += total * 0.1;
        }
        boolean hasQtyDiscount = cart.values().stream().anyMatch(q -> q > 3);
        if (hasQtyDiscount) {
            discount += total * 0.05;
        }
        if (couponCode != null && couponCode.equals("SAVE10")) {
            discount += total * 0.1;
        } else if (couponCode != null && couponCode.equals("FLAT200")) {
            discount += 200;
        }
        total -= discount;
        Order order = new Order(userId, items, total, couponCode, discount);
        orderRepository.save(order);
        cartService.clearCart(userId);
        auditLogRepository.save(new AuditLog(userId, "PLACE_ORDER", "Order " + order.getId()));
        // simulate payment
        if (Math.random() > 0.5) {
            order.setStatus(OrderStatus.PAID);
            orderRepository.save(order);
            auditLogRepository.save(new AuditLog(userId, "PAYMENT_SUCCESS", "Order " + order.getId()));
        } else {
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
            // rollback
            rollbackOrder(order);
            auditLogRepository.save(new AuditLog(userId, "PAYMENT_FAILED", "Order " + order.getId()));
        }
    }

    private void rollbackOrder(Order order) {
        for (OrderItem item : order.getItems()) {
            productService.releaseStock(item.getProductId(), item.getQuantity(), order.getUserId());
        }
    }

    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null && order.getStatus() != OrderStatus.CANCELLED) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            rollbackOrder(order);
            auditLogRepository.save(new AuditLog(order.getUserId(), "CANCEL_ORDER", "Order " + orderId));
        }
    }

    public void returnProduct(Long orderId, Long productId, Integer qty) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order != null) {
            // update order total, etc.
            productService.releaseStock(productId, qty, order.getUserId());
            auditLogRepository.save(new AuditLog(order.getUserId(), "RETURN_PRODUCT", "Order " + orderId + " product " + productId));
        }
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}