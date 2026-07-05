package com.portfolio.orderservice.service;

import com.portfolio.orderservice.dto.OrderStatusEvent;
import com.portfolio.orderservice.model.Order;
import com.portfolio.orderservice.model.OrderStatus;
import com.portfolio.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderStatusConsumer {

    private final OrderRepository orderRepository;

    @KafkaListener(topics = "order-status-events", groupId = "order-service-group")
    public void handleStatusUpdate(OrderStatusEvent event) {
        log.info("Received status update for orderId={} -> status={}", event.getOrderId(), event.getStatus());

        orderRepository.findById(event.getOrderId()).ifPresentOrElse(order -> {
            try {
                order.setStatus(OrderStatus.valueOf(event.getStatus()));
                orderRepository.save(order);
                log.info("Order {} updated to status {}", order.getId(), order.getStatus());
            } catch (IllegalArgumentException ex) {
                log.error("Unknown status value received: {}", event.getStatus());
            }
        }, () -> log.warn("Received status update for unknown orderId={}", event.getOrderId()));
    }
}
