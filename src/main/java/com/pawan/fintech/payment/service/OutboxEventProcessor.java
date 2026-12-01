package com.pawan.fintech.payment.service;

import com.pawan.fintech.payment.entity.OutboxEvent;
import com.pawan.fintech.payment.entity.OutboxStatus;
import com.pawan.fintech.payment.event.PaymentEvent;
import com.pawan.fintech.payment.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class OutboxEventProcessor {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxEventProcessor.class);

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @Value("${app.kafka.topic.payment-events}")
    private String topic;

    public OutboxEventProcessor(
            OutboxEventRepository outboxEventRepository,
            KafkaTemplate<String, PaymentEvent> kafkaTemplate
    ) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:5000}")
    @Transactional
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxEventRepository.findTop50ByStatusInOrderByCreatedAtAsc(
                        List.of(OutboxStatus.PENDING, OutboxStatus.FAILED)
                );

        for (OutboxEvent event : events) {
            try {
                PaymentEvent paymentEvent = event.toPaymentEvent();

                kafkaTemplate.send(
                        topic,
                        event.getPaymentReference(),
                        paymentEvent
                ).get(10, TimeUnit.SECONDS);

                event.markPublished();

                log.info(
                        "Outbox event published: eventId={}, paymentReference={}",
                        event.getEventId(),
                        event.getPaymentReference()
                );

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                log.error("Outbox publishing interrupted for eventId={}",
                        event.getEventId(), exception);
                break;

            } catch (Exception exception) {
                event.markFailed(exception.getMessage());

                log.error(
                        "Outbox publishing failed: eventId={}, retryCount={}, status={}",
                        event.getEventId(),
                        event.getRetryCount(),
                        event.getStatus(),
                        exception
                );
            }
        }
    }
}