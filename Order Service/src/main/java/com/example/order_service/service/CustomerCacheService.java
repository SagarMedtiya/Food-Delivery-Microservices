package com.example.order_service.service;

import com.example.order_service.client.CustomerClient;
import com.example.order_service.dto.CustomerDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class CustomerCacheService {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private CustomerClient customerClient;

    private static final String CACHE_KEY_PREFIX = "customer:";
    private static final long CACHE_TTL = 3600;

    public CustomerDTO getCustomerWithCache(Long customerId) {
        String key = CACHE_KEY_PREFIX + customerId;
        //Try to get from cache
        CustomerDTO cached = (customerDTO) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            System.out.println("Cache HIT for customer: " + customerId);
            return cached;
        }
        //Cache miss - fetch from customer service
        System.out.println("Cache MISS for customer: " + customerId);
        CustomerDTO customer = customerClient.getCustomer(customerId);

        //Store in cache
        redisTemplate.opsForValue().set(key, customer, CACHE_TTL, TimeUnit.SECONDS);
        return customer;
    }

    public void evictCustomerCache(Long customerId) {
        String key = CACHE_KEY_PREFIX + customerId;
        redisTemplate.delete(key);
        System.out.println("Cache evicted for customer: " + customerId);
    }
}


















