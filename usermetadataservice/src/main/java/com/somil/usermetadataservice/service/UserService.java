package com.somil.usermetadataservice.service;

import com.somil.usermetadataservice.domain.User;
import com.somil.usermetadataservice.exception.UserNotFoundException;
import com.somil.usermetadataservice.idempotency.IdempotencyStore;
import com.somil.usermetadataservice.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository repository;
    private final IdempotencyStore idempotencyStore;

    @Retry(name = "dbRetry", fallbackMethod = "fallbackCreateUser")
    @CircuitBreaker(name = "dbCircuitBreaker", fallbackMethod = "fallbackCreateUser")
    public User createUser(User user, String idempotencyKey) {

        if (idempotencyStore.isProcessed(idempotencyKey)) {
            return repository.findById(user.getUserid()).orElse(user);
        }

        user.setCreatedAt(LocalDateTime.now());
        User saved = repository.save(user);

        idempotencyStore.markProcessed(idempotencyKey);
        return saved;
    }

    public User fallbackCreateUser(User user, String key, Throwable t) {
        throw new RuntimeException("DB failure: " + t.getMessage());
    }

    public User getUser(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}