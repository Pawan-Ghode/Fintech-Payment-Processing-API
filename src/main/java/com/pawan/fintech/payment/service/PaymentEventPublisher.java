package com.pawan.fintech.payment.service;

import com.pawan.fintech.payment.entity.Payment;
import com.pawan.fintech.payment.entity.PaymentAttempt;
import com.pawan.fintech.payment.event.PaymentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.UUID;

@Service
public class PaymentEventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentEventPublisher.class);

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @Value("${app.kafka.topic.payment-events}")
    private String topic;

    public PaymentEventPublisher(
            KafkaTemplate<String, PaymentEvent> kafkaTemplate
    ) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(Payment payment, String eventType) {

        Integer attemptNumber = payment.getAttempts()
                .stream()
                .max(Comparator.comparing(PaymentAttempt::getAttemptNumber))
                .map(PaymentAttempt::getAttemptNumber)
                .orElse(0);

        PaymentEvent event = new PaymentEvent(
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

        try {
            kafkaTemplate.send(
                    topic,
                    payment.getPaymentReference(),
                    event
            ).whenComplete((result, exception) -> {
                if (exception != null) {
                    log.error(
                            "Failed to publish payment event: {}",
                            eventType,
                            exception
                    );
                } else {
                    log.info(
                            "Payment event published: type={}, reference={}, topic={}",
                            eventType,
                            payment.getPaymentReference(),
                            topic
                    );
                }
            });
        } catch (RuntimeException exception) {
            log.error(
                    "Unable to submit payment event: {}",
                    eventType,
                    exception
            );
        }
    }
}