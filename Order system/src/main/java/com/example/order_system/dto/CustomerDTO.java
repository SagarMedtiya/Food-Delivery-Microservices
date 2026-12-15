package com.example.order_system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CustomerDTO {
    private Long id;

    @NotBlank(message="Name is required")
    private String name;
    @Email(message="Invalid email format")
    private String email;
    private String phone;
    private String address;
    private String role;
    private boolean active;
}


