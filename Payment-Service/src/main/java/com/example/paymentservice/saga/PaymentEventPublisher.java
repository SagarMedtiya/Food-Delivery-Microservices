package com.example.paymentservice.saga;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;
import com.example.commonlib.event.OrderEvent;
@Component
public class PaymentEventPublisher {
    @Autowired
    private StreamBridge streamBridge;
    public void publishPaymentProcessed(OrderEvent event){
        event.setEventType("PAYMENT_PROCESSED");
        streamBridge.send("payment-processed-out", event);
        System.out.println("Published PAYMENT_PROCESSED event for order: " + event.getOrderId());
    }
    public void publishPaymentFailed(OrderEvent event){
        event.setEventType("PAYMENT_FAILED");
        streamBridge.send("payment-failed-out", event);
        System.out.println("Published PAYMENT_FAILED event for order: "+ event.getOrderId());
    }
}














