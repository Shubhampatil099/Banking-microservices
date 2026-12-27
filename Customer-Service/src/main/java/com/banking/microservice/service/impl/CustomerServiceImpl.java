
package com.banking.microservice.service.impl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.banking.microservice.dto.CustomerRequest;
import com.banking.microservice.dto.CustomerResponse;
import com.banking.microservice.entity.Customer;
import com.banking.microservice.exception.CustomerNotFoundException;
import com.banking.microservice.exception.DuplicateCustomerException;
import com.banking.microservice.repository.CustomerRepository;
import com.banking.microservice.service.CustomerService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    private final ModelMapper modelMapper;

    // Create customer
    @Override
    public CustomerResponse createCustomer(CustomerRequest request) {

        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateCustomerException(
                    "Email already registered");
        }

        if (customerRepository.existsByMobileNumber(
                request.getMobileNumber())) {

            throw new DuplicateCustomerException(
                    "Mobile number already registered");
        }

        Customer customer = modelMapper.map(
                request, Customer.class);

        customer.setStatus("ACTIVE");

        Customer savedCustomer =
                customerRepository.save(customer);

        return modelMapper.map(
                savedCustomer, CustomerResponse.class);
    }

    // Get customer by ID
    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                "Customer not found with ID: "
                                + customerId));

        return modelMapper.map(
                customer, CustomerResponse.class);
    }

    // Get all customers
    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(customer ->
                        modelMapper.map(
                                customer,
                                CustomerResponse.class))
                .toList();
    }

    // Update customer
    @Override
    public CustomerResponse updateCustomer(
            Long customerId,
            CustomerRequest request) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                "Customer not found with ID: "
                                + customerId));

        customerRepository.findByEmail(request.getEmail())
                .filter(existing ->
                        !existing.getCustomerId().equals(customerId))
                .ifPresent(existing -> {
                    throw new DuplicateCustomerException(
                            "Email already registered");
                });

        customerRepository.findByMobileNumber(
                request.getMobileNumber())
                .filter(existing ->
                        !existing.getCustomerId().equals(customerId))
                .ifPresent(existing -> {
                    throw new DuplicateCustomerException(
                            "Mobile number already registered");
                });

        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setMobileNumber(request.getMobileNumber());
        customer.setAddress(request.getAddress());

        Customer updatedCustomer =
                customerRepository.save(customer);

        return modelMapper.map(
                updatedCustomer, CustomerResponse.class);
    }

    // Soft delete customer
    @Override
    public String deleteCustomer(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                "Customer not found with ID: "
                                + customerId));

        customer.setStatus("INACTIVE");

        customerRepository.save(customer);

        return "Customer deactivated successfully";
    }
}
