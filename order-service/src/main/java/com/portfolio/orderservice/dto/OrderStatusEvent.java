package com.portfolio.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event consumed from Kafka topic "order-status-events", published by inventory-service
 * once it has processed the stock check for an order (CONFIRMED or REJECTED).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusEvent implements Serializable {
    private Long orderId;
    private String status; // CONFIRMED or REJECTED
    private String reason; // populated when REJECTED
}
