package com.pawan.fintech.payment.entity;

import com.pawan.fintech.payment.event.PaymentEvent;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
    name = "outbox_events",
    indexes = {
        @Index(name = "idx_outbox_status_created", columnList = "status, created_at")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_outbox_event_id", columnNames = "event_id")
    }
)
public class OutboxEvent {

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OutboxStatus status;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "last_error", length = 2000)
    private String lastError;

    protected OutboxEvent() {
    }

    public OutboxEvent(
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
        this.eventId = eventId;
        this.eventType = eventType;
        this.paymentReference = paymentReference;
        this.orderReference = orderReference;
        this.amount = amount;
        this.currency = currency;
        this.paymentStatus = paymentStatus;
        this.attemptNumber = attemptNumber;
        this.occurredAt = occurredAt;
        this.status = OutboxStatus.PENDING;
        this.retryCount = 0;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public PaymentEvent toPaymentEvent() {
        return new PaymentEvent(
                eventId,
                eventType,
                paymentReference,
                orderReference,
                amount,
                currency,
                paymentStatus,
                attemptNumber,
                occurredAt
        );
    }

    public void markPublished() {
        this.status = OutboxStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.lastError = null;
    }

    public void markFailed(String errorMessage) {
        this.retryCount++;

        if (this.retryCount >= 5) {
            this.status = OutboxStatus.DEAD;
        } else {
            this.status = OutboxStatus.FAILED;
        }

        if (errorMessage != null && errorMessage.length() > 2000) {
            errorMessage = errorMessage.substring(0, 2000);
        }

        this.lastError = errorMessage;
    }

    public Long getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public OutboxStatus getStatus() {
        return status;
    }

    public Integer getRetryCount() {
        return retryCount;
    }
}