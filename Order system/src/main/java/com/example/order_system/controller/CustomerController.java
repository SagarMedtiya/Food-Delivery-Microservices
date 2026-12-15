package com.example.order_system.controller;

import com.example.order_system.dto.CustomerDTO;
import com.example.order_system.dto.CustomerRegistrationRequest;
import com.example.order_system.dto.LoginRequest;
import com.example.order_system.dto.LoginResponse;
import com.example.order_system.entity.Customer;
import com.example.order_system.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody CustomerRegistrationRequest request){
        try{
            Customer customer = customerService.registerCustomer(request);
            CustomerDTO response = customerService.getCustomerDTO(customer.getId());
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }catch(Exception e){
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request){
        try{
            Customer customer = customerService.authenticate(request.getEmail(), request.getPassword());
            // generate JWT token
            String token = jwtUtil.generateToken(customer.getEmail(), customer.getRole());

            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setId(customer.getId());
            response.setEmail(customer.getEmail());
            response.setName(customer.getName());
            response.setRole(customer.getRole());
            return ResponseEntity.ok(response);
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getCustomer(@PathVariable Long id){
        try{
            CustomerDTO customer = customerService.getCustomerDTO(id);
            return ResponseEntity.ok(customer);
        }catch(Exception e){
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/exists/{id}")
    public ResponseEntity<Boolean> customerExists(@PathVariable Long id){
        return ResponseEntity.ok(customerService.customerExists(id));
    }
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers(){
        return ResponseEntity.ok(customerService.getAllCustomers());
    }
}
