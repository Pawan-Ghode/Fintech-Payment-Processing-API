package com.pawan.fintech.payment.service;

import com.pawan.fintech.payment.entity.OutboxEvent;
import com.pawan.fintech.payment.entity.Payment;
import com.pawan.fintech.payment.entity.PaymentAttempt;
import com.pawan.fintech.payment.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.UUID;

@Service
public class PaymentEventPublisher {

    private final OutboxEventRepository outboxEventRepository;

    public PaymentEventPublisher(
            OutboxEventRepository outboxEventRepository
    ) {
        this.outboxEventRepository = outboxEventRepository;
    }

    public void publish(Payment payment, String eventType) {

        Integer attemptNumber = payment.getAttempts()
                .stream()
                .max(Comparator.comparing(PaymentAttempt::getAttemptNumber))
                .map(PaymentAttempt::getAttemptNumber)
                .orElse(0);

        OutboxEvent event = new OutboxEvent(
                UUID.randomUUID().toString(),
                eventType,
                payment.getPaymentReference(),
                payment.getOrderReference(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus().name(),
                attemptNumber,
                Instant.now()
        );

        outboxEventRepository.save(event);
    }
}