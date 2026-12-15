package com.example.order_service.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserEvent {
    private String eventId;
    private String eventType;
    private String email;
    private String name;
    private String role;
    private LocalDateTime timeStamp;
}
