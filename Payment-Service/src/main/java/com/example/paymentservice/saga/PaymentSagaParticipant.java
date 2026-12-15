package com.example.paymentservice.saga;

import com.example.commonlib.event.OrderEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class PaymentSagaParticipant {

    @Autowired
    private PaymentEventPublisher eventPublisher;
    @Bean
    public Consumer<OrderEvent> orderCreated(){
        return event ->{
            System.out.println("📥 Payment Service received ORDER_CREATED event for order: " + event.getOrderId());
            //simulate payment processing
            boolean success = processPayment(event.getAmount());

            if(success){
                eventPublisher.publishPaymentProcessed(event);
            }else{
                eventPublisher.publishPaymentFailed(event);
            }

        };

    }
    private boolean processPayment(Double amount){
        //simulate payment logic (amount < 5000 succeeds, > 5000 failed)
        if(amount <=5000){
            System.out.println("Payment successful for amount: $"+ amount);
            return true;
        }
        else{
            System.out.println("Payment failed for amount: $"+ amount);
            return false;
        }
    }
}

















