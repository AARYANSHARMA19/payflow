package com.aaryansharma.payflow.payment;

import com.aaryansharma.payflow.payment.dto.PaymentRequest;
import com.aaryansharma.payflow.payment.dto.PaymentResponse;
import com.aaryansharma.payflow.ratelimit.RateLimiter;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * REST endpoint for submitting payments. Supports an {@code Idempotency-Key}
 * header and enforces per-caller rate limiting.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final RateLimiter rateLimiter;

    public PaymentController(PaymentService paymentService, RateLimiter rateLimiter) {
        this.paymentService = paymentService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(
            @Valid @RequestBody PaymentRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            Authentication authentication) {

        String principal = authentication != null ? authentication.getName() : "anonymous";
        if (!rateLimiter.tryAcquire(principal)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded");
        }

        PaymentResponse response = paymentService.process(request, idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
