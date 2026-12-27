package com.banking.microservice.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.banking.microservice.dto.AccountRequest;
import com.banking.microservice.dto.AccountResponse;
import com.banking.microservice.service.AccountService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    // Create account
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody AccountRequest request) {

        AccountResponse response =
                accountService.createAccount(request);

        return new ResponseEntity<>(
                response, HttpStatus.CREATED);
    }

    // Get account by ID
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccountById(
            @PathVariable Long accountId) {

        return ResponseEntity.ok(
                accountService.getAccountById(accountId));
    }

    // Get all accounts
    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {

        return ResponseEntity.ok(
                accountService.getAllAccounts());
    }

    // Get accounts by customer ID
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AccountResponse>>
            getAccountsByCustomerId(
                    @PathVariable Long customerId) {

        return ResponseEntity.ok(
                accountService.getAccountsByCustomerId(customerId));
    }
    
    //update customer
    @PutMapping("/{accountId}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable Long accountId,
            @Valid @RequestBody AccountRequest request) {

        AccountResponse response =
                accountService.updateAccount(accountId, request);

        return ResponseEntity.ok(response);
    }
    
    //Delete the account 
    
    @DeleteMapping("/{accountId}")
    public ResponseEntity<AccountResponse> deleteAccount(
            @PathVariable Long accountId) {

        return ResponseEntity.ok(
                accountService.deleteAccountNumberByAccountId(accountId));
    }
}