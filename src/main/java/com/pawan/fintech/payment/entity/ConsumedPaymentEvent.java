package com.pawan.fintech.payment.entity;

import com.pawan.fintech.payment.event.PaymentEvent;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
    name = "consumed_payment_events",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_consumed_event_id", columnNames = "event_id")
    },
    indexes = {
        @Index(name = "idx_consumed_payment_reference", columnList = "payment_reference")
    }
)
public class ConsumedPaymentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 60)
    private String eventType;

    @Column(name = "payment_reference", nullable = false, length = 36)
    private String paymentReference;

    @Column(name = "order_reference", nullable = false, length = 100)
    private String orderReference;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "payment_status", nullable = false, length = 20)
    private String paymentStatus;

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "consumed_at", nullable = false)
    private Instant consumedAt;

    @Lob
    @Column(name = "event_payload", nullable = false, columnDefinition = "TEXT")
    private String eventPayload;

    protected ConsumedPaymentEvent() {
    }

    public ConsumedPaymentEvent(PaymentEvent event, String eventPayload) {
        this.eventId = event.eventId();
        this.eventType = event.eventType();
        this.paymentReference = event.paymentReference();
        this.orderReference = event.orderReference();
        this.amount = event.amount();
        this.currency = event.currency();
        this.paymentStatus = event.paymentStatus();
        this.attemptNumber = event.attemptNumber();
        this.occurredAt = event.occurredAt();
        this.consumedAt = Instant.now();
        this.eventPayload = eventPayload;
    }

    public Long getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public String getOrderReference() {
        return orderReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public Instant getConsumedAt() {
        return consumedAt;
    }
}