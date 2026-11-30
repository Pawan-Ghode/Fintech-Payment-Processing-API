package com.pawan.fintech.payment.event;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentEvent(
        String eventId,
        String eventType,
        String paymentReference,
        String orderReference,
        BigDecimal amount,
        String currency,
        String paymentStatus,
        Integer attemptNumber,
        Instant occurredAt
) {
}