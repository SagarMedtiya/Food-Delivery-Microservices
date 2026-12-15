package com.example.order_service.events;

import com.example.order_service.entity.UserEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class UserEventConsumer {
    @Bean
    public Consumer<UserEvent> userEvnet() {
        return event -> {
            System.out.println("Received user event: " + event.getEventType());
            System.out.println("User: " + event.getEmail());
            System.out.println("Role: " + event.getRole());

            //Stroe user info into the cache, update something
            if ("USER_REGISTERED".equals(event.getEventType())) {
                System.out.printf("New user registered: " + event.getName());
            }
        };
    }
}























