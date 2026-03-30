package com.ecommerce.orderservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Scanner;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    public void startConsole() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Order Service Console:");
            System.out.println("1. Place Order");
            System.out.println("2. List Orders");
            System.out.println("3. List Orders by User ID");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            switch (choice) {
                case 1:
                    placeOrder(scanner);
                    break;
                case 2:
                    listOrders();
                    break;
                case 3:
                    listOrdersByUserId(scanner);
                    break;
                case 4:
                    System.out.println("Exiting Order Service.");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void placeOrder(Scanner scanner) {
        System.out.print("User ID: ");
        Long userId = scanner.nextLong();
        System.out.print("Product ID: ");
        Long productId = scanner.nextLong();
        System.out.print("Quantity: ");
        Integer quantity = scanner.nextInt();
        System.out.print("Total Price: ");
        Double totalPrice = scanner.nextDouble();
        scanner.nextLine(); // consume newline
        Order order = new Order(userId, productId, quantity, totalPrice);
        orderRepository.save(order);
        System.out.println("Order placed successfully.");
    }

    private void listOrders() {
        List<Order> orders = orderRepository.findAll();
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
        } else {
            orders.forEach(o -> System.out.println("ID: " + o.getId() + ", User ID: " + o.getUserId() + ", Product ID: " + o.getProductId() + ", Quantity: " + o.getQuantity() + ", Total: " + o.getTotalPrice()));
        }
    }

    private void listOrdersByUserId(Scanner scanner) {
        System.out.print("User ID: ");
        Long userId = scanner.nextLong();
        scanner.nextLine(); // consume newline
        List<Order> orders = orderRepository.findByUserId(userId);
        if (orders.isEmpty()) {
            System.out.println("No orders found for user ID: " + userId);
        } else {
            orders.forEach(o -> System.out.println("ID: " + o.getId() + ", Product ID: " + o.getProductId() + ", Quantity: " + o.getQuantity() + ", Total: " + o.getTotalPrice()));
        }
    }
}