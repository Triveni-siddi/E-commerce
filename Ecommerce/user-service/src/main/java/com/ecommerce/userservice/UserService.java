package com.ecommerce.userservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Scanner;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public void startConsole() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("User Service Console:");
            System.out.println("1. Register User");
            System.out.println("2. List Users");
            System.out.println("3. Find User by Email");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            switch (choice) {
                case 1:
                    registerUser(scanner);
                    break;
                case 2:
                    listUsers();
                    break;
                case 3:
                    findUserByEmail(scanner);
                    break;
                case 4:
                    System.out.println("Exiting User Service.");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void registerUser(Scanner scanner) {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        User user = new User(name, email, password);
        userRepository.save(user);
        System.out.println("User registered successfully.");
    }

    private void listUsers() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            System.out.println("No users found.");
        } else {
            users.forEach(u -> System.out.println("ID: " + u.getId() + ", Name: " + u.getName() + ", Email: " + u.getEmail()));
        }
    }

    private void findUserByEmail(Scanner scanner) {
        System.out.print("Email: ");
        String email = scanner.nextLine();
        User user = userRepository.findByEmail(email);
        if (user != null) {
            System.out.println("Found User: ID: " + user.getId() + ", Name: " + user.getName() + ", Email: " + user.getEmail());
        } else {
            System.out.println("User not found.");
        }
    }
}