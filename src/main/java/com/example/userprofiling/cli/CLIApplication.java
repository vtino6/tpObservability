package com.example.userprofiling.cli;

import com.example.userprofiling.entity.Product;
import com.example.userprofiling.entity.User;
import com.example.userprofiling.service.ProductService;
import com.example.userprofiling.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

@Configuration
public class CLIApplication {
    
    private static final Logger log = LoggerFactory.getLogger(CLIApplication.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Bean
    @org.springframework.core.annotation.Order(2)
    public CommandLineRunner cliRunner(UserService userService, ProductService productService) {
        return args -> {
            if (java.util.Arrays.asList(args).contains("--scenarios")) {
                return;
            }
            
            Scanner scanner = new Scanner(System.in);
            boolean running = true;
            
            System.out.println("=== User Profiling Application ===");
            System.out.println("Welcome!");
            System.out.flush();
            
            // Ask user if they want to create new user or use existing
            User user = null;
            while (user == null) {
                System.out.println("\nOptions:");
                System.out.println("1. Create a new user");
                System.out.println("2. Use an existing user");
                int choice = getIntInput(scanner, "Enter your choice (1 or 2): ");
                
                if (choice == 1) {
                    user = createUser(scanner, userService);
                    if (user == null) {
                        System.out.println("Failed to create user. Please try again.");
                        continue;
                    }
                    System.out.println("\nUser created successfully!");
                } else if (choice == 2) {
                    user = selectExistingUser(scanner, userService);
                    if (user == null) {
                        System.out.println("User not found. Please try again.");
                        continue;
                    }
                    System.out.println("\nUser selected successfully!");
                } else {
                    System.out.println("Invalid choice. Please enter 1 or 2.");
                    continue;
                }
            }
            
            System.out.println("\nLogged in as:");
            System.out.println("User ID: " + user.getId());
            System.out.println("Name: " + user.getName());
            System.out.println("Email: " + user.getEmail());
            
            // Set user context in MDC for logging
            org.slf4j.MDC.put("userId", user.getId().toString());
            org.slf4j.MDC.put("userName", user.getName());
            
            // Main menu loop
            while (running) {
                displayMenu();
                int choice = getIntInput(scanner, "Enter your choice: ");
                
                try {
                    switch (choice) {
                        case 1:
                            displayAllProducts(productService);
                            break;
                        case 2:
                            fetchProductById(scanner, productService);
                            break;
                        case 3:
                            addNewProduct(scanner, productService);
                            break;
                        case 4:
                            deleteProduct(scanner, productService);
                            break;
                        case 5:
                            updateProduct(scanner, productService);
                            break;
                        case 6:
                            running = false;
                            System.out.println("Thank you for using the application!");
                            break;
                        default:
                            System.out.println("Invalid choice. Please try again.");
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                    log.error("Error in CLI operation", e);
                }
                
                if (running) {
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                }
            }
            
            scanner.close();
        };
    }
    
    private User createUser(Scanner scanner, UserService userService) {
        System.out.println("\n=== Create User ===");
        System.out.flush();
        
        Long id = getLongInput(scanner, "Enter user ID: ");
        
        // Check if user already exists
        try {
            User existing = userService.getUserById(id);
            if (existing != null) {
                System.out.println("\nUser with ID " + id + " already exists!");
                System.out.println("Name: " + existing.getName());
                System.out.println("Email: " + existing.getEmail());
                System.out.print("Do you want to use this existing user? (y/n): ");
                String response = scanner.nextLine().trim().toLowerCase();
                if (response.equals("y") || response.equals("yes")) {
                    return existing;
                } else {
                    System.out.println("Please choose a different user ID.");
                    return null;
                }
            }
        } catch (Exception e) {
            // User doesn't exist, continue with creation
        }
        
        System.out.print("Enter name: ");
        System.out.flush();
        String name = scanner.nextLine();
        
        Integer age = getIntInput(scanner, "Enter age: ");
        
        System.out.print("Enter email: ");
        System.out.flush();
        String email = scanner.nextLine();
        
        System.out.print("Enter password: ");
        System.out.flush();
        String password = scanner.nextLine();
        
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setAge(age);
        user.setEmail(email);
        user.setPassword(password);
        
        try {
            return userService.createUser(user);
        } catch (Exception e) {
            System.out.println("Error creating user: " + e.getMessage());
            if (e.getMessage().contains("already exists")) {
                System.out.println("Please choose a different user ID.");
            }
            return null;
        }
    }
    
    private User selectExistingUser(Scanner scanner, UserService userService) {
        System.out.println("\n=== Select Existing User ===");
        Long id = getLongInput(scanner, "Enter user ID: ");
        
        try {
            return userService.getUserById(id);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
    
    private void displayMenu() {
        System.out.println("\n=== Product Management Menu ===");
        System.out.println("1. Display all products");
        System.out.println("2. Fetch product by ID");
        System.out.println("3. Add new product");
        System.out.println("4. Delete product by ID");
        System.out.println("5. Update product");
        System.out.println("6. Exit");
    }
    
    private void displayAllProducts(ProductService productService) {
        System.out.println("\n=== All Products ===");
        try {
            List<Product> products = productService.getAllProducts();
            if (products != null && !products.isEmpty()) {
                products.forEach(product -> {
                    System.out.println("ID: " + product.getId() + 
                                     ", Name: " + product.getName() + 
                                     ", Price: " + product.getPrice() + 
                                     ", Expiration: " + product.getExpirationDate());
                });
            } else {
                System.out.println("No products found.");
            }
        } catch (Exception e) {
            System.out.println("Error fetching products: " + e.getMessage());
        }
    }
    
    private void fetchProductById(Scanner scanner, ProductService productService) {
        System.out.println("\n=== Fetch Product by ID ===");
        Long id = getLongInput(scanner, "Enter product ID: ");
        
        try {
            Product product = productService.getProductById(id);
            System.out.println("Product found:");
            System.out.println("ID: " + product.getId());
            System.out.println("Name: " + product.getName());
            System.out.println("Price: " + product.getPrice());
            System.out.println("Expiration Date: " + product.getExpirationDate());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void addNewProduct(Scanner scanner, ProductService productService) {
        System.out.println("\n=== Add New Product ===");
        
        System.out.print("Enter product ID: ");
        Long id = scanner.nextLong();
        scanner.nextLine();
        
        System.out.print("Enter product name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter price: ");
        Double price = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter expiration date (yyyy-MM-dd): ");
        String dateStr = scanner.nextLine();
        LocalDate expirationDate;
        try {
            expirationDate = LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd");
            return;
        }
        
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setExpirationDate(expirationDate);
        
        try {
            Product created = productService.addProduct(product);
            System.out.println("Product added successfully!");
            System.out.println("ID: " + created.getId());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void deleteProduct(Scanner scanner, ProductService productService) {
        System.out.println("\n=== Delete Product ===");
        Long id = getLongInput(scanner, "Enter product ID to delete: ");
        
        try {
            productService.deleteProduct(id);
            System.out.println("Product deleted successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private void updateProduct(Scanner scanner, ProductService productService) {
        System.out.println("\n=== Update Product ===");
        Long id = getLongInput(scanner, "Enter product ID to update: ");
        
        System.out.print("Enter new product name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter new price: ");
        Double price = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Enter new expiration date (yyyy-MM-dd): ");
        String dateStr = scanner.nextLine();
        LocalDate expirationDate;
        try {
            expirationDate = LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd");
            return;
        }
        
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setExpirationDate(expirationDate);
        
        try {
            Product updated = productService.updateProduct(id, product);
            System.out.println("Product updated successfully!");
            System.out.println("Updated ID: " + updated.getId());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private int getIntInput(Scanner scanner, String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Invalid input. Please enter a number: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }
    
    private Long getLongInput(Scanner scanner, String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextLong()) {
            System.out.print("Invalid input. Please enter a number: ");
            scanner.next();
        }
        Long value = scanner.nextLong();
        scanner.nextLine();
        return value;
    }
}

