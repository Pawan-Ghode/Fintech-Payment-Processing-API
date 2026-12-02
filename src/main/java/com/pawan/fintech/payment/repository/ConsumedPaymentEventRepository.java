package com.pawan.fintech.payment.repository;

import com.pawan.fintech.payment.entity.ConsumedPaymentEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumedPaymentEventRepository
        extends JpaRepository<ConsumedPaymentEvent, Long> {

    boolean existsByEventId(String eventId);
}