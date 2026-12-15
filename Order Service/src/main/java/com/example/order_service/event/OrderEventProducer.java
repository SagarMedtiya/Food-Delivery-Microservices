package com.example.order_service.event;

import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.order-status-changed}")
    private String orderStatusChangedTopic;
    @Value("${kafka.topics.order-cancelled}")
    private String orderCancelledTopic;

    public void publishOrderCreatedEvent(Order order){
        
    }
    public void sendOrderCreatedEvent(Order order){
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .restaurantId(order.getRestaurantId())
                .items(order.getItems())
                .totalAmount(order.getTotalAmount())
                .timestamp(Instant.now())
                .build();
        kafkaTemplate.send("order-created", order.getId(), event);
    }
    public void sendOrderStatusChangedEvent(String orderId, OrderStatus status){
        OrderStatusEvent event = new OrderStatusEvent(orderId, status);
        kafkaTemplate.send("order-status-changed", orderId, event);
    }
}















