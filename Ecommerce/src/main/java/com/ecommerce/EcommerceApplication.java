package com.ecommerce;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.Scanner;
import java.util.Map;

@SpringBootApplication
public class EcommerceApplication implements CommandLineRunner {

    @Autowired
    private ProductService productService;

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    public static void main(String[] args) {
        SpringApplication.run(EcommerceApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        Long currentUserId = 1L; // assume user 1 for simplicity
        String couponCode = null;
        while (true) {
            System.out.println("E-commerce CLI Menu:");
            System.out.println("1. Add Product");
            System.out.println("2. View Products");
            System.out.println("3. Add to Cart");
            System.out.println("4. Remove from Cart");
            System.out.println("5. View Cart");
            System.out.println("6. Apply Coupon");
            System.out.println("7. Place Order");
            System.out.println("8. Cancel Order");
            System.out.println("9. View Orders");
            System.out.println("10. Low Stock Alert");
            System.out.println("11. Return Product");
            System.out.println("12. Simulate Concurrent Users");
            System.out.println("13. View Logs");
            System.out.println("14. Trigger Failure Mode");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            switch (choice) {
                case 1:
                    addProduct(scanner);
                    break;
                case 2:
                    viewProducts();
                    break;
                case 3:
                    addToCart(scanner, currentUserId);
                    break;
                case 4:
                    removeFromCart(scanner, currentUserId);
                    break;
                case 5:
                    viewCart(currentUserId, couponCode);
                    break;
                case 6:
                    couponCode = applyCoupon(scanner);
                    break;
                case 7:
                    placeOrder(currentUserId, couponCode);
                    couponCode = null;
                    break;
                case 8:
                    cancelOrder(scanner);
                    break;
                case 9:
                    viewOrders();
                    break;
                case 10:
                    lowStockAlert();
                    break;
                case 11:
                    returnProduct(scanner);
                    break;
                case 12:
                    simulateConcurrentUsers();
                    break;
                case 13:
                    viewLogs();
                    break;
                case 14:
                    triggerFailureMode();
                    break;
                case 0:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void addProduct(Scanner scanner) {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String desc = scanner.nextLine();
        System.out.print("Price: ");
        Double price = scanner.nextDouble();
        System.out.print("Stock: ");
        Integer stock = scanner.nextInt();
        scanner.nextLine();
        productService.addProduct(name, desc, price, stock);
        System.out.println("Product added.");
    }

    private void viewProducts() {
        productService.getAllProducts().forEach(p -> 
            System.out.println("ID: " + p.getId() + ", Name: " + p.getName() + ", Price: " + p.getPrice() + ", Available Stock: " + p.getAvailableStock())
        );
    }

    private void addToCart(Scanner scanner, Long userId) {
        System.out.print("Product ID: ");
        Long productId = scanner.nextLong();
        System.out.print("Quantity: ");
        Integer qty = scanner.nextInt();
        scanner.nextLine();
        cartService.addToCart(userId, productId, qty);
    }

    private void removeFromCart(Scanner scanner, Long userId) {
        System.out.print("Product ID: ");
        Long productId = scanner.nextLong();
        System.out.print("Quantity: ");
        Integer qty = scanner.nextInt();
        scanner.nextLine();
        cartService.removeFromCart(userId, productId, qty);
    }

    private void viewCart(Long userId, String couponCode) {
        Map<Long, Integer> cart = cartService.getCart(userId);
        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
        } else {
            cart.forEach((pid, qty) -> {
                Product p = productService.getProductById(pid);
                if (p != null) {
                    System.out.println("Product: " + p.getName() + ", Qty: " + qty + ", Price: " + p.getPrice());
                }
            });
            System.out.println("Total: " + cartService.calculateTotal(userId, couponCode));
        }
    }

    private String applyCoupon(Scanner scanner) {
        System.out.print("Coupon Code: ");
        String code = scanner.nextLine();
        System.out.println("Coupon applied.");
        return code;
    }

    private void placeOrder(Long userId, String couponCode) {
        orderService.placeOrder(userId, couponCode);
    }

    private void cancelOrder(Scanner scanner) {
        System.out.print("Order ID: ");
        Long orderId = scanner.nextLong();
        scanner.nextLine();
        orderService.cancelOrder(orderId);
    }

    private void viewOrders() {
        orderService.getAllOrders().forEach(o -> 
            System.out.println("ID: " + o.getId() + ", User: " + o.getUserId() + ", Total: " + o.getTotal() + ", Status: " + o.getStatus())
        );
    }

    private void lowStockAlert() {
        productService.getLowStockProducts().forEach(p -> 
            System.out.println("Low stock: " + p.getName() + " - " + p.getAvailableStock())
        );
    }

    private void returnProduct(Scanner scanner) {
        System.out.print("Order ID: ");
        Long orderId = scanner.nextLong();
        System.out.print("Product ID: ");
        Long productId = scanner.nextLong();
        System.out.print("Quantity: ");
        Integer qty = scanner.nextInt();
        scanner.nextLine();
        orderService.returnProduct(orderId, productId, qty);
    }

    private void simulateConcurrentUsers() {
        // simulate two threads trying to buy the same product
        Thread t1 = new Thread(() -> {
            cartService.addToCart(1L, 1L, 5);
        });
        Thread t2 = new Thread(() -> {
            cartService.addToCart(2L, 1L, 5);
        });
        t1.start();
        t2.start();
        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Simulation done.");
    }

    private void viewLogs() {
        auditLogRepository.findAll().forEach(log -> 
            System.out.println(log.getTimestamp() + " - " + log.getAction() + " - " + log.getDetails())
        );
    }

    private void triggerFailureMode() {
        // randomly fail next operation
        System.out.println("Failure mode triggered.");
    }
}