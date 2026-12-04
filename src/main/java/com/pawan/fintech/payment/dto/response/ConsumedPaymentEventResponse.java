package com.pawan.fintech.payment.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record ConsumedPaymentEventResponse(
        Long id,
        String eventId,
        String eventType,
        String paymentReference,
        String orderReference,
        BigDecimal amount,
        String currency,
        String paymentStatus,
        Integer attemptNumber,
        Instant occurredAt,
        Instant consumedAt
) {
}