package com.somil.usermetadataservice.controller;

import com.somil.usermetadataservice.domain.User;
import com.somil.usermetadataservice.metrics.MetricsService;
import com.somil.usermetadataservice.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;
    private final MetricsService metrics;

    @PostMapping
    public ResponseEntity<?> createUser(
            @RequestBody User user,
            @RequestHeader("Idempotency-Key") String key,
            HttpServletRequest request
    ) {
        long start = System.currentTimeMillis();
        String requestId = UUID.randomUUID().toString();

        metrics.incrementTotal();

        try {
            User saved = userService.createUser(user, key);
            metrics.incrementSuccess();

            log.info("REQ_ID={} SUCCESS latency={}ms", requestId, System.currentTimeMillis() - start);
            return ResponseEntity.ok(saved);

        } catch (Exception e) {
            metrics.incrementFailure();
            log.error("REQ_ID={} ERROR={} latency={}ms", requestId, e.getMessage(), System.currentTimeMillis() - start);
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUser(id));
    }
}