package com.portfolio.inventoryservice.service;

import com.portfolio.inventoryservice.dto.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-events", groupId = "inventory-service-group")
    public void handleOrderCreated(OrderEvent event) {
        log.info("Received order event: orderId={} productId={} quantity={}",
                event.getOrderId(), event.getProductId(), event.getQuantity());

        inventoryService.processOrder(
                event.getOrderId(),
                event.getProductId(),
                event.getProductName(),
                event.getQuantity()
        );
    }
}
