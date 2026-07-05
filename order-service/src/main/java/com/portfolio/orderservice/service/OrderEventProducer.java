package com.portfolio.orderservice.service;

import com.portfolio.orderservice.dto.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private static final String TOPIC = "order-events";

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public void publishOrderCreated(OrderEvent event) {
        log.info("Publishing order event for orderId={} to topic={}", event.getOrderId(), TOPIC);
        kafkaTemplate.send(TOPIC, String.valueOf(event.getOrderId()), event);
    }
}
