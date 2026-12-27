
package com.banking.microservice.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CustomerResponse {

    private Long customerId;

    private String firstName;

    private String lastName;

    private String email;

    private String mobileNumber;

    private String address;

    private String status;

    private LocalDateTime createdAt;
}
