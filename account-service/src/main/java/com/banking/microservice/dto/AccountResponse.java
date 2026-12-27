
package com.banking.microservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AccountResponse {

    private Long accountId;

    private Long customerId;

    private String accountNumber;

    private String accountType;

    private BigDecimal balance;

    private String status;

    private LocalDateTime createdAt;
}