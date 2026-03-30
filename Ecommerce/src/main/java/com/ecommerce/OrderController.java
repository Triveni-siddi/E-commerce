package com.ecommerce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/{userId}")
    public String placeOrder(@PathVariable Long userId, @RequestParam(required = false) String coupon) {
        orderService.placeOrder(userId, coupon);
        return "Order placed";
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @DeleteMapping("/{orderId}/cancel")
    public String cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return "Order cancelled";
    }

    @PostMapping("/{orderId}/return")
    public String returnProduct(@PathVariable Long orderId, @RequestParam Long productId, @RequestParam Integer qty) {
        orderService.returnProduct(orderId, productId, qty);
        return "Product returned";
    }
}