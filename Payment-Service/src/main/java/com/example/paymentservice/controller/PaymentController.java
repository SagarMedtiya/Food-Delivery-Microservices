package com.example.paymentservice.controller;

import com.example.paymentservice.dto.PaymentRequest;
import com.example.paymentservice.dto.PaymentResponse;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @PostMapping("/process")
    public PaymentResponse processPayment(@RequestBody PaymentRequest paymentRequest){
        PaymentResponse response = new PaymentResponse();
        //Simulate payment processing
        //In real scenario, integrate with stripe, paypal, razorplay
        if(paymentRequest.getAmount() == null || paymentRequest.getAmount() <=0){
            response.setStatus("FAILED");
            response.setMessage("Invalid payment amount");
            return response;
        }
        if(paymentRequest.getAmount() > 10000){
            response.setStatus("FAILED");
            response.setMessage("Amount exceeds limit");
            return response;
        }
        //simulate successful payment
        response.setTransactionId(UUID.randomUUID().toString());
        response.setStatus("SUCCESS");
        response.setMessage("Payment processed successfully");
        return response;
    }
    @GetMapping("/health")
    public String health(){
        return "Payment Service is running";
    }
 }


















