package com.example.order_service.saga;

import com.example.commonlib.event.OrderEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;
import com.example.commonlib.event.OrderEvent;

@Component
public class OrderEventPublisher {
    @Autowired
    private StreamBridge streamBridge;
    //Topics to add
    private static final String ORDER_CREATED_TOPIC = "order-created-out";
    private static final String ORDER_CANCELLED_TOPIC = "order-cancelled-out";
    private static final String PAYMENT_FAILED_TOPIC = "payment-failed-out";

    public void publishOrderCreated(OrderEvent event) {
        event.setEventType("ORDER_CREATED");
        streamBridge.send(ORDER_CREATED_TOPIC, event);
        System.out.println("Published ORDER_CREATED event for order: " + event.getOrderId());
    }

    public void publishPaymentFailed(OrderEvent event) {
        event.setEventType("PAYMENT_FAILED");
        streamBridge.send("payment-failed-out", event);
        System.out.println("Published PAYMENT_FAILED event for order: " + event.getOrderId());
    }
}


















