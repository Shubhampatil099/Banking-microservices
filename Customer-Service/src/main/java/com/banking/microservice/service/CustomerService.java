
package com.banking.microservice.service;

import java.util.List;

import com.banking.microservice.dto.CustomerRequest;
import com.banking.microservice.dto.CustomerResponse;



public interface CustomerService {

    CustomerResponse createCustomer(CustomerRequest request);

    CustomerResponse getCustomerById(Long customerId);

    List<CustomerResponse> getAllCustomers();

    CustomerResponse updateCustomer(
            Long customerId,
            CustomerRequest request);

    String deleteCustomer(Long customerId);
}
