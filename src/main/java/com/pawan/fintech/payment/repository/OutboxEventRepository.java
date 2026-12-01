package com.pawan.fintech.payment.repository;

import com.pawan.fintech.payment.entity.OutboxEvent;
import com.pawan.fintech.payment.entity.OutboxStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OutboxEvent> findTop50ByStatusInOrderByCreatedAtAsc(
            List<OutboxStatus> statuses
    );
}