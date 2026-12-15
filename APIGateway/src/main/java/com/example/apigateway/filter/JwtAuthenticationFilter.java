package com.example.apigateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import java.security.Key;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {
    @Value("${jwt.secret}")
    private String secret;

    public JwtAuthenticationFilter(){
        super(Config.class);
    }
    @Override
    public GatewayFilter apply(Config config){
        return (exchange, chain) ->{
            //List of public endpoints that dont require authentication
            List<String> publicEndpoints = List.of(
                "/api/customers/register",
                    "/api/customers/login",
                    "/actuator/health"
            );
            String path = exchange.getRequest().getURI().getPath();

            //skip authentication for public endpoints
            if(publicEndpoints.stream().anyMatch(path::startsWith)){
                return chain.filter(exchange);
            }
            //Extract token from Authorization header
            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

            if(authHeader == null || !authHeader.startsWith("Bearer ")){
                return onError(exchange, "No valid authorization header", HttpStatus.UNAUTHORIZED);
            }
            String token = authHeader.substring(7);
            try{
                //Validate token
                Key key = Keys.hmacShaKeyFor(secret.getBytes());
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(key)
                        .build()
                        .parseClaimsJws(token)
                        .getBody();

                String email = claims.getSubject();
                String role = claims.get("role", String.class);

                //Add user info to headers for downstream services
                ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                        .header("X-User-Email", email)
                        .header("X-User-Role", role)
                        .build();

                ServerWebExchange mutatedExchange = exchange.mutate()
                        .request(mutatedRequest)
                        .build();

                //Role-based autjorization for admin endpoints
                if(path.startsWith("/api/admin") && !"ADMIN".equals(role)){
                    return onError(exchange, "Access denied. Admin role required.", HttpStatus.FORBIDDEN);
                }
                return chain.filter(mutatedExchange);
            }catch(Exception e){
                return onError(exchange, "Invalid token: "+ e.getMessage(), HttpStatus.UNAUTHORIZED);
            }
        };
    }
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status){
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }
    public static class Config{
        //Configuration properties
    }
}






















