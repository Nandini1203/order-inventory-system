package com.portfolio.inventoryservice.service;

import com.portfolio.inventoryservice.dto.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderStatusProducer {

    private static final String TOPIC = "order-status-events";

    private final KafkaTemplate<String, OrderStatusEvent> kafkaTemplate;

    public void publishStatus(OrderStatusEvent event) {
        log.info("Publishing status event orderId={} status={}", event.getOrderId(), event.getStatus());
        kafkaTemplate.send(TOPIC, String.valueOf(event.getOrderId()), event);
    }
}
