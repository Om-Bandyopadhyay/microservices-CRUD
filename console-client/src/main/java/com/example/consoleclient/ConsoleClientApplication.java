package com.example.consoleclient;

import com.example.consoleclient.api.ProductApiClient;
import com.example.consoleclient.ui.ProductConsole;

import java.net.URI;
import java.util.Scanner;

// Entry point. Wires the API client into the console UI and starts the menu.
// The backend URL can be passed as the first argument, or set with the PRODUCT_API_URL environment variable.
public class ConsoleClientApplication {

    private static final String DEFAULT_URL = "http://localhost:8080/api/products";

    public static void main(String[] args) {
        String url = args.length > 0
                ? args[0]
                : System.getenv().getOrDefault("PRODUCT_API_URL", DEFAULT_URL);

        ProductApiClient api = new ProductApiClient(URI.create(url));

        try (Scanner in = new Scanner(System.in)) {
            new ProductConsole(api, in).run();
        }
    }
}
