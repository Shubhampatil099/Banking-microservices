package com.banking.microservice.service.imp;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.banking.microservice.client.CustomerClient;
import com.banking.microservice.dto.AccountRequest;
import com.banking.microservice.dto.AccountResponse;
import com.banking.microservice.dto.CustomerResponse;
import com.banking.microservice.entity.Account;
import com.banking.microservice.exception.AccountNotFoundException;
import com.banking.microservice.exception.CustomerNotFoundException;
import com.banking.microservice.repository.AccountRepository;
import com.banking.microservice.service.AccountService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    private final CustomerClient customerClient;

    private final ModelMapper modelMapper;

    private final SecureRandom secureRandom = new SecureRandom();

    // Create Account
    @Override
    public AccountResponse createAccount(AccountRequest request) {

        CustomerResponse customer =
                customerClient.getCustomerById(request.getCustomerId());

        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        if (!"ACTIVE".equalsIgnoreCase(customer.getStatus())) {
            throw new RuntimeException("Customer is not active");
        }

        Account account = new Account();

        System.out.println("After object creation: " + account.getAccountId());

        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getBalance());
        account.setAccountNumber(generateAccountNumber());
        account.setStatus("ACTIVE");

        System.out.println("Before save: " + account.getAccountId());

        Account savedAccount = accountRepository.save(account);

        return modelMapper.map(savedAccount, AccountResponse.class);
    }
    
    // Generate unique account number
    private String generateAccountNumber() {

        for (int i = 0; i < 10; i++) {

            String accountNumber = "10"
                    + String.format("%010d",
                    secureRandom.nextInt(1_000_000_000));

            if (!accountRepository.existsByAccountNumber(accountNumber)) {
                return accountNumber;
            }
        }

        throw new IllegalStateException(
                "Unable to generate unique account number");
    }

    // Get account by ID
    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found with ID: " + accountId));

        return modelMapper.map(account, AccountResponse.class);
    }

    // Get all accounts
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {

        return accountRepository.findAll()
                .stream()
                .map(account ->
                        modelMapper.map(account, AccountResponse.class))
                .toList();
    }

    // Get accounts by customer ID
    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByCustomerId(Long customerId) {

        // Validate customer using Customer Service
        CustomerResponse customer =
                customerClient.getCustomerById(customerId);

        if (customer == null) {
            throw new CustomerNotFoundException(
                    "Customer not found with ID: " + customerId);
        }

        return accountRepository.findByCustomerId(customerId)
                .stream()
                .map(account ->
                        modelMapper.map(account, AccountResponse.class))
                .toList();
    }

 // Update Account
    @Override
    public AccountResponse updateAccount(
            Long accountId, AccountRequest request) {

        // Step 1: Check account exists
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found with ID: " + accountId));

        // Step 2: Validate customer using WebClient
        CustomerResponse customer =
                customerClient.getCustomerById(request.getCustomerId());

        if (customer == null) {
            throw new CustomerNotFoundException(
                    "Customer not found with ID: " + request.getCustomerId());
        }

        // Step 3: Check customer status
        if (!"ACTIVE".equalsIgnoreCase(customer.getStatus())) {
            throw new IllegalStateException(
                    "Inactive customer cannot update account");
        }

        // Step 4: Update account details
        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());

        // Do not change account number or balance here.
        // Balance should be updated through controlled banking operations.

        // Step 5: Save updated account
        Account updatedAccount = accountRepository.save(account);

        // Step 6: Convert Entity to Response DTO
        return modelMapper.map(updatedAccount, AccountResponse.class);
    }

    @Override
    public AccountResponse deleteAccountNumberByAccountId(Long accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found with ID: " + accountId));

        AccountResponse response =
                modelMapper.map(account, AccountResponse.class);

        accountRepository.deleteById(accountId);

        return response;
    }
    
    
}