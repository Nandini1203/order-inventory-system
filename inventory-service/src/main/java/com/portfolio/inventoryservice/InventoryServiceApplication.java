package com.portfolio.inventoryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.portfolio.inventoryservice.model.Product;
import com.portfolio.inventoryservice.repository.ProductRepository;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    /**
     * Seeds a few sample products on startup so the API is usable immediately.
     */
    @Bean
    public CommandLineRunner seedData(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                productRepository.save(new Product(null, "Wireless Mouse", 50, 25));
                productRepository.save(new Product(null, "Mechanical Keyboard", 30, 25));
                productRepository.save(new Product(null, "USB-C Hub", 100, 25));
                productRepository.save(new Product(null, "27-inch Monitor", 15, 25));
            }
        };
    }
}
