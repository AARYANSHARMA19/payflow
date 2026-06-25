package com.aaryansharma.payflow.payment;

import com.aaryansharma.payflow.event.PaymentEvent;
import com.aaryansharma.payflow.event.PaymentEventPublisher;
import com.aaryansharma.payflow.fraud.FraudProperties;
import com.aaryansharma.payflow.fraud.FraudResult;
import com.aaryansharma.payflow.fraud.FraudScoringService;
import com.aaryansharma.payflow.fraud.ScoringContext;
import com.aaryansharma.payflow.payment.dto.PaymentRequest;
import com.aaryansharma.payflow.payment.dto.PaymentResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Orchestrates payment processing: idempotency check, fraud scoring,
 * persistence, and event publication.
 */
@Service
public class PaymentService {

    private static final List<String> REPLAY_REASON = List.of("Idempotent replay");

    private final PaymentRepository repository;
    private final FraudScoringService fraudScoringService;
    private final FraudProperties fraudProperties;
    private final PaymentEventPublisher eventPublisher;

    public PaymentService(PaymentRepository repository,
                          FraudScoringService fraudScoringService,
                          FraudProperties fraudProperties,
                          PaymentEventPublisher eventPublisher) {
        this.repository = repository;
        this.fraudScoringService = fraudScoringService;
        this.fraudProperties = fraudProperties;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PaymentResponse process(PaymentRequest request, String idempotencyKey) {
        boolean hasKey = idempotencyKey != null && !idempotencyKey.isBlank();

        if (hasKey) {
            var existing = repository.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                return toResponse(existing.get(), REPLAY_REASON);
            }
        }

        FraudResult result = scoreTransaction(request);

        Payment payment = new Payment(
                hasKey ? idempotencyKey : null,
                request.customerId(),
                request.amount(),
                request.currency().toUpperCase(),
                request.country().toUpperCase(),
                result.decision(),
                result.score());

        Payment saved;
        try {
            saved = repository.save(payment);
        } catch (DataIntegrityViolationException race) {
            // A concurrent request with the same idempotency key won the race.
            if (hasKey) {
                return repository.findByIdempotencyKey(idempotencyKey)
                        .map(p -> toResponse(p, REPLAY_REASON))
                        .orElseThrow(() -> race);
            }
            throw race;
        }

        eventPublisher.publish(new PaymentEvent(
                saved.getId(), saved.getCustomerId(), saved.getAmount(),
                saved.getCurrency(), saved.getStatus(), saved.getRiskScore(),
                saved.getCreatedAt()));

        return toResponse(saved, result.reasons());
    }

    private FraudResult scoreTransaction(PaymentRequest request) {
        Instant windowStart = Instant.now()
                .minus(fraudProperties.velocityWindowMinutes(), ChronoUnit.MINUTES);
        long recentCount = repository.countByCustomerIdAndCreatedAtAfter(
                request.customerId(), windowStart);

        ScoringContext context = new ScoringContext(
                request.amount(), request.currency(), request.country(), recentCount);
        return fraudScoringService.score(context);
    }

    private PaymentResponse toResponse(Payment p, List<String> reasons) {
        return new PaymentResponse(
                p.getId(), p.getCustomerId(), p.getAmount(), p.getCurrency(),
                p.getCountry(), p.getStatus(), p.getRiskScore(), reasons, p.getCreatedAt());
    }
}
