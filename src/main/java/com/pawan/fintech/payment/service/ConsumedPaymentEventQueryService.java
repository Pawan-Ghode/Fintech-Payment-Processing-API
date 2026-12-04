package com.pawan.fintech.payment.service;

import com.pawan.fintech.payment.dto.response.ConsumedPaymentEventResponse;
import com.pawan.fintech.payment.entity.ConsumedPaymentEvent;
import com.pawan.fintech.payment.repository.ConsumedPaymentEventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ConsumedPaymentEventQueryService {

    private final ConsumedPaymentEventRepository repository;

    public ConsumedPaymentEventQueryService(
            ConsumedPaymentEventRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ConsumedPaymentEventResponse> getAllEvents() {
        return repository.findAllByOrderByConsumedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ConsumedPaymentEventResponse getEventById(String eventId) {
        ConsumedPaymentEvent event = repository.findByEventId(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Consumed payment event not found: " + eventId
                ));

        return toResponse(event);
    }

    @Transactional(readOnly = true)
    public List<ConsumedPaymentEventResponse> getEventsByPaymentReference(
            String paymentReference
    ) {
        return repository
                .findByPaymentReferenceOrderByConsumedAtDesc(paymentReference)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ConsumedPaymentEventResponse toResponse(
            ConsumedPaymentEvent event
    ) {
        return new ConsumedPaymentEventResponse(
                event.getId(),
                event.getEventId(),
                event.getEventType(),
                event.getPaymentReference(),
                event.getOrderReference(),
                event.getAmount(),
                event.getCurrency(),
                event.getPaymentStatus(),
                event.getAttemptNumber(),
                event.getOccurredAt(),
                event.getConsumedAt()
        );
    }
}