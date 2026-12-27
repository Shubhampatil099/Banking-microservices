package com.banking.microservice.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.Data;

@Entity
@Table(
    name = "ACCOUNTS",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "UK_ACCOUNT_NUMBER",
            columnNames = "ACCOUNT_NUMBER"
        )
    }
)
@Data
public class Account {

    @Id
    @GeneratedValue(
        strategy = GenerationType.SEQUENCE,
        generator = "account_seq"
    )
    @SequenceGenerator(
        name = "account_seq",
        sequenceName = "ACCOUNT_SEQ",
        allocationSize = 1
    )
    @Column(name = "ACCOUNT_ID")
    private Long accountId;

    @Column(name = "CUSTOMER_ID", nullable = false)
    private Long customerId;

    @Column(name = "ACCOUNT_NUMBER", nullable = false, unique = true, length = 20)
    private String accountNumber;

    @Column(name = "ACCOUNT_TYPE")
    private String accountType;

    @Column(name = "BALANCE", precision = 15, scale = 2)
    private BigDecimal balance;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();

        if (this.status == null) {
            this.status = "ACTIVE";
        }
    }
}