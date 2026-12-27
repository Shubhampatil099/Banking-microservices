package com.banking.microservice.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.banking.microservice.dto.CustomerResponse;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CustomerClient {

    private final WebClient customerWebClient;
    @CircuitBreaker(
            name = "customerService",
            fallbackMethod = "customerServiceFallback"
        )
    @Retry(name = "customerService")
    public CustomerResponse getCustomerById(Long customerId) {

        return customerWebClient
                .get()
                .uri("/api/customers/{customerId}", customerId)
                .retrieve()
                .bodyToMono(CustomerResponse.class)
                .block();
    }
    
    // Fallback method
    public CustomerResponse customerServiceFallback(
            Long customerId, Throwable ex) {

        throw new IllegalStateException(
                "Customer Service is currently unavailable. Please try again later.",
                ex
        );
    }
}
