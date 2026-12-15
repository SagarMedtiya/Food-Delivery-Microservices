package com.example.apigateway.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeUnit;

@Component
public class RateLimitingFilter  implements GlobalFilter {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final int MAX_REQUESTS = 100; // per minute
    private static final int TIME_WINDOW = 60; //seconds

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){
        String email = exchange.getRequest().getHeaders().getFirst("X-User-Email");
        if(email == null){
            return chain.filter(exchange);  //Skip for non-authenticated
        }
        String key ="rate_limit:" + email;
        Long requests = redisTemplate.opsForValue().increment(key);
        if(requests == 1){
            redisTemplate.expire(key, TIME_WINDOW, TimeUnit.SECONDS);
        }
        if(requests > MAX_REQUESTS){
            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            return exchange.getResponse().setComplete();
        }
        return chain.filter(exchange);
    }

}






















