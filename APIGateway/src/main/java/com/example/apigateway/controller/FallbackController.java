package com.example.apigateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class FallbackController {
    @GetMapping("/fallback/customers")
    public Map<String, String> customerServiceFallback(){
        Map<String, String> response = new HashMap<>();
        response.put("status", "DOWN");
        response.put("message", "Customer service is currently unavailable.Please try again later.");
        response.put("service","customer-service");
        return response;
    }

    @GetMapping("/fallback/orders")
    public Map<String, String> orderServiceFallback() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "DOWN");
        response.put("message", "Order service is currently unavailable. Please try again later.");
        response.put("service", "order-service");
        return response;
    }

    @GetMapping("/fallback/payments")
    public Map<String, String> paymentServiceFallback() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "DOWN");
        response.put("message", "Payment service is currently unavailable. Please try again later.");
        response.put("service", "payment-service");
        return response;
    }
}


















