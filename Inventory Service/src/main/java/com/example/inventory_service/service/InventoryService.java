package com.example.inventory_service.service;

import com.example.inventory_service.repository.InventoryRepository;
import jakarta.persistence.Cacheable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics ="order-created", groupId ="inventory-group")
    public void handleOrderCreated(OrderCreatedEvent event){
        boolean hasStock = checkAndReserveStock(event.getOrderId(), event.getItems());
        if(hasStock){
            InventoryReservedEvent reservedEvent = new InventoryReservedEvent(
                    event.getOrderId(), true
            );
            kafkaTemplate.send("inventory-reserved", event.getOrderId(), reservedEvent);

        }else{
            //notiy order servuce about insufficient stock
            kafkaTemplate.send("inventory-failed", event.getOrderId(), new InventoryFailedEvent(event.getOrderId(), "Insufficient stock"));
        }
    }
    @Cacheable(value = "restaurant-items", key= "#restaurantId")
    public List<InventoryItem> getRestaurantInventory(String restaurantId){
        return inventoryRepository.findByRestaurantId(restaurantId);
    }
}



















