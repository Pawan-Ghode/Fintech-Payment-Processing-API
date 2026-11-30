package com.pawan.fintech.payment.service;

import com.pawan.fintech.payment.dto.request.CreatePaymentRequest;
import com.pawan.fintech.payment.dto.response.PaymentAttemptResponse;
import com.pawan.fintech.payment.dto.response.PaymentResponse;
import com.pawan.fintech.payment.entity.Payment;
import com.pawan.fintech.payment.entity.PaymentAttempt;
import com.pawan.fintech.payment.entity.PaymentStatus;
import com.pawan.fintech.payment.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentEventPublisher eventPublisher;

    public PaymentService(
            PaymentRepository paymentRepository,
            PaymentEventPublisher eventPublisher
    ) {
        this.paymentRepository = paymentRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PaymentResponse createPayment(
            CreatePaymentRequest request,
            String idempotencyKey
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key header is required"
            );
        }

        idempotencyKey = idempotencyKey.trim();

        if (idempotencyKey.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Idempotency-Key cannot exceed 100 characters"
            );
        }

        var existingPayment =
                paymentRepository.findByIdempotencyKey(idempotencyKey);

        if (existingPayment.isPresent()) {
            Payment payment = existingPayment.get();

            boolean sameRequest =
                    payment.getOrderReference().equals(request.orderReference())
                    && payment.getAmount().compareTo(request.amount()) == 0
                    && payment.getCurrency().equals(request.currency());

            if (!sameRequest) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key was already used with a different request"
                );
            }

            return mapToResponse(payment);
        }

        Payment payment = new Payment(
                request.orderReference(),
                request.amount(),
                request.currency()
        );

        payment.setIdempotencyKey(idempotencyKey);
        payment.addAttempt(
                new PaymentAttempt(1, PaymentStatus.CREATED.name())
        );

        Payment savedPayment = paymentRepository.save(payment);

        eventPublisher.publish(savedPayment, "PAYMENT_CREATED");

        return mapToResponse(savedPayment);
    }

    @Transactional
    public PaymentResponse updatePaymentStatus(
            String paymentReference,
            PaymentStatus newStatus
    ) {
        Payment payment = paymentRepository
                .findByPaymentReference(paymentReference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found with reference: " + paymentReference
                ));

        try {
            payment.transitionTo(newStatus);
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    exception.getMessage()
            );
        }

        payment.updateLatestAttemptStatus(newStatus.name());

        eventPublisher.publish(payment, "PAYMENT_STATUS_UPDATED");

        return mapToResponse(payment);
    }

    @Transactional
    public PaymentResponse retryPayment(String paymentReference) {
        Payment payment = paymentRepository
                .findByPaymentReference(paymentReference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found with reference: " + paymentReference
                ));

        try {
            payment.retry();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    exception.getMessage()
            );
        }

        eventPublisher.publish(payment, "PAYMENT_RETRY_STARTED");

        return mapToResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentAttemptResponse> getPaymentAttempts(
            String paymentReference
    ) {
        Payment payment = paymentRepository
                .findByPaymentReference(paymentReference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found with reference: " + paymentReference
                ));

        return payment.getAttempts()
                .stream()
                .sorted(Comparator.comparing(PaymentAttempt::getAttemptNumber))
                .map(attempt -> new PaymentAttemptResponse(
                        payment.getPaymentReference(),
                        attempt.getAttemptNumber(),
                        attempt.getStatus(),
                        attempt.getAttemptedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found with ID: " + id
                ));

        return mapToResponse(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByReference(String paymentReference) {
        Payment payment = paymentRepository
                .findByPaymentReference(paymentReference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found with reference: " + paymentReference
                ));

        return mapToResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByOrderReference(
            String orderReference
    ) {
        return paymentRepository.findByOrderReference(orderReference)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return new PaymentResponse(
                payment.getPaymentReference(),
                payment.getOrderReference(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }
}