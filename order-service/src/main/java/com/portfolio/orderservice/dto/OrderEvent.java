package com.portfolio.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Event published to Kafka topic "order-events" whenever a new order is created.
 * Consumed by inventory-service to adjust stock levels.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent implements Serializable {
    private Long orderId;
    private Long productId;
    private String productName;
    private Integer quantity;
    private String customerName;
    private LocalDateTime eventTime;
}
