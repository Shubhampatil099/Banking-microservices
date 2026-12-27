package com.banking.microservice.service;


import java.util.List;


import com.banking.microservice.dto.AccountRequest;
import com.banking.microservice.dto.AccountResponse;


public interface AccountService {
    
    AccountResponse createAccount(AccountRequest request);

    AccountResponse getAccountById(Long accountId);

    List<AccountResponse> getAllAccounts();

    List<AccountResponse> getAccountsByCustomerId(Long customerId);
    
    AccountResponse updateAccount(Long accountId, AccountRequest request);
    
    AccountResponse deleteAccountNumberByAccountId(Long accountId);
}