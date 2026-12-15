package com.example.order_system.service;

import com.example.order_system.dto.CustomerDTO;
import com.example.order_system.dto.CustomerRegistrationRequest;
import com.example.order_system.entity.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import com.example.order_system.repository.CustomerRespository;
@Service
public class CustomerService {
    @Autowired
    private CustomerRespository customerRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    public Customer registerCustomer(CustomerRegistrationRequest request){
        //Check if email already exists
        if(customerRepository.existsByEmail(request.getEmail())){
            throw new RuntimeException("Customer with email "+ request.getEmail() + " already exists");
        }
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        return customerRepository.save(customer);
    }
    public Customer authenticate(String email, String password){
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        if(!passwordEncoder.matches(password, customer.getPassword())){
            throw new RuntimeException("Invalid password");
        }
        return customer;
    }
    public Customer getCustomer(Long id){
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
    }
    public CustomerDTO getCustomerDTO(Long id){
        Customer customer = getCustomer(id);
        CustomerDTO dto = new CustomerDTO();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setAddress(customer.getAddress());
        dto.setRole(customer.getRole());
        dto.setActive(customer.isActive());
        return dto;
    }

    public List<Customer> getAllCustomers(){
        return customerRepository.findAll();
    }
    public boolean customerExists(Long id){
        return customerRepository.existsById(id);
    }
    public Customer updateCustomer(Long id, Customer customerDetails){
        Customer customer = getCustomer(id);
        customer.setName(customerDetails.getName());
        customer.setEmail(customerDetails.getEmail());
        customer.setPhone(customerDetails.getPhone());
        return customerRepository.save(customer);
    }
    public void deleteCustomer(Long id){
        customerRepository.deleteById(id);
    }


}
