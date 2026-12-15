package com.example.commonlib.event;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class OrderEvent {
    private String eventId = UUID.randomUUID().toString();
    private String eventType;
    private Long orderId;
    private Long customerId;
    private Double amount;
    private String productName;
    private Integer quantity;
    private String status;
    private String transactionId;
    private String errorMessage;
    private LocalDateTime timestamp = LocalDateTime.now();
}






















