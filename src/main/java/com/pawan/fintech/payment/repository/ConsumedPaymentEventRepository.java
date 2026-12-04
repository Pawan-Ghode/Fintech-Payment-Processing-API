package com.pawan.fintech.payment.repository;

import com.pawan.fintech.payment.entity.ConsumedPaymentEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConsumedPaymentEventRepository
        extends JpaRepository<ConsumedPaymentEvent, Long> {

    boolean existsByEventId(String eventId);

    Optional<ConsumedPaymentEvent> findByEventId(String eventId);

    List<ConsumedPaymentEvent> findAllByOrderByConsumedAtDesc();

    List<ConsumedPaymentEvent> findByPaymentReferenceOrderByConsumedAtDesc(
            String paymentReference
    );
}