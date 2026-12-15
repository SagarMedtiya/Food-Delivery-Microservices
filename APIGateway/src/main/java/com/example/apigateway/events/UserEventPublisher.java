package com.example.apigateway.events;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class UserEventPublisher {
    @Autowired
    private StreamBridge streamBridge;

    public void publishUserLogin(String email, String role){
        UserEvent event = new UserEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType("USER_LOGIN");
        event.setEmail(email);
        event.setRole(role);
        event.setTimeStamp(LocalDateTime.now());

        streamBridge.send("userEvent-out", event);
        System.out.println("Published USER_LOGIN event for: "+ email);
    }
    public void publishUserRegistration(String email, String name){
        UserEvent event = new UserEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType("USER_REGISTERED");
        event.setEmail(email);
        event.setName(name);
        event.setTimeStamp(LocalDateTime.now());

        streamBridge.send("userEvent-out", event);
        System.out.println("Published USER_REGISTERED event for: "+ email);
    }
}





















