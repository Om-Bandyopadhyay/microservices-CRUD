package com.example.consoleclient.ui;

import com.example.consoleclient.api.ApiException;
import com.example.consoleclient.api.ProductApiClient;
import com.example.consoleclient.model.Product;
import com.example.consoleclient.model.ProductInput;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

// The text UI: shows the menu, reads what the user types, calls the API and prints the result.
// It never talks HTTP directly; that is ProductApiClient's job.
public class ProductConsole {

    private final ProductApiClient api;
    private final Scanner in;

    public ProductConsole(ProductApiClient api, Scanner in) {
        this.api = api;
        this.in = in;
    }

    public void run() {
        System.out.println("=== Product Console Client ===");
        while (true) {
            System.out.println();
            System.out.println("1. Create product");
            System.out.println("2. List all products");
            System.out.println("3. Get product by id");
            System.out.println("4. Update product");
            System.out.println("5. Delete product");
            System.out.println("0. Exit");

            String choice = ask("Choose an option: ");
            try {
                switch (choice) {
                    case "1" -> create();
                    case "2" -> listAll();
                    case "3" -> showOne();
                    case "4" -> update();
                    case "5" -> delete();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Unknown option, please try again.");
                }
            } catch (ApiException e) {
                // Errors from the server (404, 400 validation, service down) are shown, and the menu continues
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                // Bad input typed by the user, such as a non-numeric price
                System.out.println("Invalid input: " + e.getMessage());
            }
        }
    }

    private void create() {
        System.out.println("-- New product --");
        Product created = api.create(readProductInput());
        System.out.println("Created:");
        printProduct(created);
    }

    private void listAll() {
        List<Product> products = api.findAll();
        if (products.isEmpty()) {
            System.out.println("No products yet.");
            return;
        }
        printHeader();
        products.forEach(this::printRow);
    }

    private void showOne() {
        Product product = api.findById(readId());
        printProduct(product);
    }

    private void update() {
        long id = readId();
        System.out.println("-- New values for product " + id + " --");
        Product updated = api.update(id, readProductInput());
        System.out.println("Updated:");
        printProduct(updated);
    }

    private void delete() {
        long id = readId();
        api.delete(id);
        System.out.println("Deleted product " + id + ".");
    }

    // Reads the four fields the user can enter. Server-side validation rules still apply.
    private ProductInput readProductInput() {
        String name = ask("Name: ");
        String description = ask("Description (optional): ");
        BigDecimal price = readPrice();
        int quantity = readQuantity();
        return new ProductInput(name, description.isBlank() ? null : description, price, quantity);
    }

    private long readId() {
        String raw = ask("Product id: ");
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + raw + "' is not a valid id");
        }
    }

    private BigDecimal readPrice() {
        String raw = ask("Price (e.g. 19.99): ");
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + raw + "' is not a valid price");
        }
    }

    private int readQuantity() {
        String raw = ask("Quantity in stock: ");
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + raw + "' is not a valid quantity");
        }
    }

    // Prints the prompt and returns the trimmed answer. If input is closed (e.g. piped input ends), exit cleanly.
    private String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed, exiting.");
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    private void printHeader() {
        System.out.printf("%-6s %-25s %-10s %-8s %s%n", "ID", "NAME", "PRICE", "QTY", "DESCRIPTION");
        System.out.println("-".repeat(70));
    }

    private void printRow(Product p) {
        System.out.printf("%-6s %-25s %-10s %-8s %s%n",
                p.id(),
                truncate(p.name(), 25),
                p.price(),
                p.quantity(),
                Objects.toString(p.description(), ""));
    }

    private void printProduct(Product p) {
        printHeader();
        printRow(p);
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
