package com.example.order_service.saga;

import com.example.commonlib.event.OrderEvent;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRespository;
import jakarta.transaction.Transactional;
import org.hibernate.annotations.Comment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class OrderEventConsumer {
    @Autowired
    private OrderRespository orderRespository;

    @Bean
    public Consumer<OrderEvent> paymentProcessed() {
        return event -> {
            System.out.println("Received PAYMENT_PROCESSED event for order: " + event.getOrderId());

            try {
                updateOrderStatus(event.getOrderId(), "PAID");
                System.out.println("Order " + event.getOrderId() + " updated to PAID");
            } catch (Exception e) {
                System.err.println("Failed to update order: " + e.getMessage());
            }
        };
    }

    @Bean
    public Consumer<OrderEvent> paymentFailed() {
        return event -> {
            System.out.println("❌ Received PAYMENT_FAILED event for order: " + event.getOrderId());
            try {
                updateOrderStatus(event.getOrderId(), "CANCELLED");
                System.out.println("Order " + event.getOrderId() + " updated to CANCELLED");
            } catch (Exception e) {
                System.err.println("Failed to cancel oder: "e.getMessage());
            }
        };
    }

    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        Order order = orderRespository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(status);
            orderRespository.save(order);

        } else {
            System.err.println("Order not found: " + orderId);
        }
    }
}

















