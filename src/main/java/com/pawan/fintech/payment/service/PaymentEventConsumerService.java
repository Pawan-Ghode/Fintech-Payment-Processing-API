package com.pawan.fintech.payment.service;

import com.pawan.fintech.payment.entity.ConsumedPaymentEvent;
import com.pawan.fintech.payment.event.PaymentEvent;
import com.pawan.fintech.payment.repository.ConsumedPaymentEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class PaymentEventConsumerService {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentEventConsumerService.class);

    private final ConsumedPaymentEventRepository repository;
    private final ObjectMapper objectMapper;

    public PaymentEventConsumerService(
            ConsumedPaymentEventRepository repository,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public boolean processEvent(String payload) {
        try {
            PaymentEvent event =
                    objectMapper.readValue(payload, PaymentEvent.class);

            if (event.eventId() == null || event.eventId().isBlank()) {
                throw new IllegalArgumentException("Event ID is missing");
            }

            if (repository.existsByEventId(event.eventId())) {
                log.info("Duplicate payment event ignored. Event ID: {}",
                        event.eventId());
                return false;
            }

            ConsumedPaymentEvent consumedEvent =
                    new ConsumedPaymentEvent(event, payload);

            repository.save(consumedEvent);

            log.info("Payment event consumed successfully. Event ID: {}, Type: {}",
                    event.eventId(), event.eventType());

            return true;

        } catch (Exception exception) {
            log.error("Failed to process payment event", exception);
            throw new IllegalStateException(
                    "Payment event processing failed", exception);
        }
    }
}