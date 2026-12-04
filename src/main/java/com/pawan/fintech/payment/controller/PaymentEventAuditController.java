package com.pawan.fintech.payment.controller;

import com.pawan.fintech.common.ApiResponse;
import com.pawan.fintech.payment.dto.response.ConsumedPaymentEventResponse;
import com.pawan.fintech.payment.service.ConsumedPaymentEventQueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payment-events")
public class PaymentEventAuditController {

    private final ConsumedPaymentEventQueryService eventQueryService;

    public PaymentEventAuditController(
            ConsumedPaymentEventQueryService eventQueryService
    ) {
        this.eventQueryService = eventQueryService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConsumedPaymentEventResponse>>> getAllEvents() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Consumed payment events retrieved successfully",
                        eventQueryService.getAllEvents()
                )
        );
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<ConsumedPaymentEventResponse>> getEventById(
            @PathVariable String eventId
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Consumed payment event retrieved successfully",
                        eventQueryService.getEventById(eventId)
                )
        );
    }

    @GetMapping("/payment/{paymentReference}")
    public ResponseEntity<ApiResponse<List<ConsumedPaymentEventResponse>>> getEventsByPaymentReference(
            @PathVariable String paymentReference
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment event history retrieved successfully",
                        eventQueryService.getEventsByPaymentReference(paymentReference)
                )
        );
    }
}