package com.ecommerce.productservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Scanner;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public void startConsole() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Product Service Console:");
            System.out.println("1. Add Product");
            System.out.println("2. List Products");
            System.out.println("3. Find Product by ID");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            switch (choice) {
                case 1:
                    addProduct(scanner);
                    break;
                case 2:
                    listProducts();
                    break;
                case 3:
                    findProductById(scanner);
                    break;
                case 4:
                    System.out.println("Exiting Product Service.");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void addProduct(Scanner scanner) {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Description: ");
        String description = scanner.nextLine();
        System.out.print("Price: ");
        Double price = scanner.nextDouble();
        System.out.print("Stock: ");
        Integer stock = scanner.nextInt();
        scanner.nextLine(); // consume newline
        Product product = new Product(name, description, price, stock);
        productRepository.save(product);
        System.out.println("Product added successfully.");
    }

    private void listProducts() {
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) {
            System.out.println("No products found.");
        } else {
            products.forEach(p -> System.out.println("ID: " + p.getId() + ", Name: " + p.getName() + ", Price: " + p.getPrice() + ", Stock: " + p.getStock()));
        }
    }

    private void findProductById(Scanner scanner) {
        System.out.print("ID: ");
        Long id = scanner.nextLong();
        scanner.nextLine(); // consume newline
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            System.out.println("Found Product: ID: " + product.getId() + ", Name: " + product.getName() + ", Description: " + product.getDescription() + ", Price: " + product.getPrice() + ", Stock: " + product.getStock());
        } else {
            System.out.println("Product not found.");
        }
    }
}