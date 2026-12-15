package com.example.order_service.saga;

import com.example.order_service.client.PaymentClient;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.PaymentRequest;
import com.example.order_service.dto.PaymentResponse;
import com.example.order_service.entity.Order;
import com.example.order_service.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrderSagaOrchestrator {
    @Autowired
    private OrderService orderService;

    @Autowired
    private PaymentClient paymentClient;

    public Order executeSaga(OrderRequest orderRequest) {
        //Step 1: Create order with PENDING status
        Order order = orderService.createOrder(orderRequest);

        try {
            //Step 2: Process payment
            PaymentRequest paymentRequest = new PaymentRequest();
            paymentRequest.setOrderId(order.getId());
            paymentRequest.setAmount(order.getTotalPrice());

            PaymentResponse paymentResponse = paymentClient.processPayment(paymentRequest);

            //Step 3: If payment succeeds, update order to PAID
            if ("SUCCESS".equals(paymentResponse.getStatus())) {
                order.setStatus("PAID");
                orderService.updateOrder(order);
                return order;
            } else {
                //Step 4: If payment fails, cancel order (compensating transaction)
                throw new RuntimeException("Payment failed");
            }

        } catch (Exception e) {
            //Compensating transaction: Cancel the order
            order.setStatus("CANCELLED");
            orderService.updateOrder(order);
            throw new RuntimeException("Order cancelled due to payment failure", e);
        }
    }
}









