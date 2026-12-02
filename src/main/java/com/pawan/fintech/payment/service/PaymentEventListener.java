package com.pawan.fintech.payment.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentEventListener.class);

    private final PaymentEventConsumerService consumerService;

    public PaymentEventListener(
            PaymentEventConsumerService consumerService) {
        this.consumerService = consumerService;
    }

    @KafkaListener(
        topics = "${app.kafka.topic.payment-events}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(String payload) {
        boolean processed = consumerService.processEvent(payload);

        if (processed) {
            log.info("Kafka payment event processed");
        } else {
            log.info("Kafka duplicate event skipped");
        }
    }
}