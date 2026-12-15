package com.example.order_service.controller;

import com.example.order_service.client.CustomerClient;
import com.example.order_service.client.PaymentClient;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.entity.Order;
import com.example.order_service.saga.OrderEventPublisher;
import com.example.order_service.saga.OrderSagaOrchestrator;
import com.example.order_service.service.OrderService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderEventPublisher eventPublsher;
    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private CustomerClient customerClient;

    @Autowired
    private OrderSagaOrchestrator orderSagaOrchestrator;

    @PostMapping
    @CircuitBreaker(name = "paymentService", fallbackMethod = "fallbackOrderCreation")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest orderRequest) {

        //Validate customer exists
        if (!customerClient.customerExists(orderRequest.getCustomerId())) {
            return ResponseEntity.badRequest()
                    .body("Customer not found with id: " + orderRequest.getCustomerId());
        }
        //proceed with order creation
        Order order = orderSagaOrchestrator.executeSaga(orderRequest);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
    }

    public ResponseEntity<?> fallbackOrderCreation(OrderRequest orderRequest, Exception e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Payment service is temporarily unavailable. Please try again later.");
    }
}























