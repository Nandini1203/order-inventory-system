package com.portfolio.inventoryservice.service;

import com.portfolio.inventoryservice.dto.OrderStatusEvent;
import com.portfolio.inventoryservice.model.Product;
import com.portfolio.inventoryservice.repository.ProductRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;
    private final OrderStatusProducer orderStatusProducer;
    private final MeterRegistry meterRegistry;

    /**
     * Handles an incoming order: checks stock, decrements it if available,
     * and publishes a CONFIRMED or REJECTED status event back to order-service.
     */
    public void processOrder(Long orderId, Long productId, String productName, Integer quantity) {
        Counter.builder("orders.processed")
                .tag("service", "inventory-service")
                .register(meterRegistry)
                .increment();

        Product product = productRepository.findById(productId).orElse(null);

        if (product == null) {
            log.warn("Product id={} not found for orderId={}. Rejecting order.", productId, orderId);
            publishRejection(orderId, "Product not found");
            return;
        }

        if (product.getStockQuantity() < quantity) {
            log.warn("Insufficient stock for productId={} (available={}, requested={}). Rejecting orderId={}",
                    productId, product.getStockQuantity(), quantity, orderId);
            publishRejection(orderId, "Insufficient stock");

            Counter.builder("orders.rejected")
                    .tag("reason", "insufficient_stock")
                    .register(meterRegistry)
                    .increment();
            return;
        }

        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        if (product.getStockQuantity() <= product.getLowStockThreshold()) {
            log.warn("LOW STOCK ALERT: product '{}' has only {} units left", product.getName(), product.getStockQuantity());
        }

        log.info("Stock updated for productId={}. New quantity={}", productId, product.getStockQuantity());
        orderStatusProducer.publishStatus(new OrderStatusEvent(orderId, "CONFIRMED", null));

        Counter.builder("orders.confirmed").register(meterRegistry).increment();
    }

    private void publishRejection(Long orderId, String reason) {
        orderStatusProducer.publishStatus(new OrderStatusEvent(orderId, "REJECTED", reason));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with id: " + id));
    }

    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateStock(Long id, Integer quantity) {
        Product product = getProduct(id);
        product.setStockQuantity(quantity);
        return productRepository.save(product);
    }
}
