package com.ecommerce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/cart/{userId}")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/add")
    public String addToCart(@PathVariable Long userId, @RequestParam Long productId, @RequestParam Integer quantity) {
        cartService.addToCart(userId, productId, quantity);
        return "Added to cart";
    }

    @DeleteMapping("/remove")
    public String removeFromCart(@PathVariable Long userId, @RequestParam Long productId, @RequestParam Integer quantity) {
        cartService.removeFromCart(userId, productId, quantity);
        return "Removed from cart";
    }

    @GetMapping
    public Map<Long, Integer> getCart(@PathVariable Long userId) {
        return cartService.getCart(userId);
    }

    @GetMapping("/total")
    public Double getTotal(@PathVariable Long userId, @RequestParam(required = false) String coupon) {
        return cartService.calculateTotal(userId, coupon);
    }
}