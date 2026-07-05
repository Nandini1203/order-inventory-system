package com.portfolio.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusEvent implements Serializable {
    private Long orderId;
    private String status; // CONFIRMED or REJECTED
    private String reason;
}
