package com.aaryansharma.payflow.payment;

import com.aaryansharma.payflow.event.InMemoryPaymentEventPublisher;
import com.aaryansharma.payflow.fraud.FraudDecision;
import com.aaryansharma.payflow.fraud.FraudProperties;
import com.aaryansharma.payflow.fraud.FraudScoringService;
import com.aaryansharma.payflow.fraud.rules.AmountThresholdRule;
import com.aaryansharma.payflow.fraud.rules.BlockedCountryRule;
import com.aaryansharma.payflow.fraud.rules.VelocityRule;
import com.aaryansharma.payflow.payment.dto.PaymentRequest;
import com.aaryansharma.payflow.payment.dto.PaymentResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentServiceTest {

    private PaymentRepository repository;
    private InMemoryPaymentEventPublisher publisher;
    private PaymentService service;

    @BeforeEach
    void setUp() {
        repository = mock(PaymentRepository.class);
        publisher = new InMemoryPaymentEventPublisher();
        FraudProperties props = new FraudProperties(
                new BigDecimal("5000.00"), 5, 5, List.of("XX"), 50, 80);
        FraudScoringService fraud = new FraudScoringService(
                List.of(new AmountThresholdRule(props),
                        new VelocityRule(props),
                        new BlockedCountryRule(props)),
                props);
        service = new PaymentService(repository, fraud, props, publisher);
    }

    @Test
    void processesNewPaymentAndPublishesEvent() {
        when(repository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());
        when(repository.countByCustomerIdAndCreatedAtAfter(anyString(), any())).thenReturn(0L);
        when(repository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        var request = new PaymentRequest("cust-1", new BigDecimal("100.00"), "EUR", "HU");
        PaymentResponse response = service.process(request, "key-1");

        assertThat(response.status()).isEqualTo(FraudDecision.APPROVE);
        assertThat(response.customerId()).isEqualTo("cust-1");
        verify(repository).save(any(Payment.class));
        assertThat(publisher.getPublished()).hasSize(1);
    }

    @Test
    void returnsExistingPaymentForRepeatedIdempotencyKey() {
        Payment existing = new Payment("key-1", "cust-1", new BigDecimal("100.00"),
                "EUR", "HU", FraudDecision.APPROVE, 0);
        when(repository.findByIdempotencyKey("key-1")).thenReturn(Optional.of(existing));

        var request = new PaymentRequest("cust-1", new BigDecimal("100.00"), "EUR", "HU");
        PaymentResponse response = service.process(request, "key-1");

        assertThat(response.riskReasons()).contains("Idempotent replay");
        verify(repository, never()).save(any());
        assertThat(publisher.getPublished()).isEmpty();
    }
}
