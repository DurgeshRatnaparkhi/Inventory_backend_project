package com.inventry.controller;

import com.inventry.dto.CreateRazorpayOrderRequest;
import com.inventry.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(
        name = "Payment Processing",
        description = "APIs for handling Razorpay and Cash payments, including order creation, status updates, and invoice payment tracking. " +
                "Accessible to ADMIN, MANAGER, and ACCOUNTANT roles."
)
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Log4j2
public class PaymentController {

    private final PaymentService paymentService;

    // ========================= CREATE RAZORPAY ORDER =========================

    @Operation(
            summary = "Create Razorpay Order",
            description = "Creates a Razorpay order with the specified amount, currency, and receipt ID. " +
                    "This API is used before initializing the payment on the frontend. " +
                    "Accessible by ADMIN, MANAGER, and ACCOUNTANT roles."
    )

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','ACCOUNTANT')")
    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(
            @Parameter(description = "Razorpay order request containing amount, currency, and receipt ID", required = true)
            @RequestBody CreateRazorpayOrderRequest request
    ) {
        try {
            log.info("Creating Razorpay order for receipt={}, amount={}, currency={}",
                    request.getReceipt(), request.getAmount(), request.getCurrency());
            Map<String, Object> order = paymentService.createRazorpayOrder(
                    request.getAmount(),
                    request.getCurrency(),
                    request.getReceipt()
            );
            log.info("Razorpay order created successfully: {}", order);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            log.error("Error creating Razorpay order: {}", e.getMessage(), e);
            return ResponseEntity.status(500)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ========================= UPDATE RAZORPAY PAYMENT STATUS =========================

    @Operation(
            summary = "Update Razorpay Payment Status",
            description = "Updates the payment status of a Razorpay order after successful payment confirmation from the frontend. " +
                    "Requires orderId, paymentId, and related invoiceId to be passed. " +
                    "Accessible by ADMIN, MANAGER, and ACCOUNTANT roles."
    )

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','ACCOUNTANT')")
    @PostMapping("/update-status")
    public ResponseEntity<?> updateRazorpayStatus(
            @Parameter(description = "Razorpay Order ID", required = true) @RequestParam String orderId,
            @Parameter(description = "Razorpay Payment ID", required = true) @RequestParam String paymentId,
            @Parameter(description = "Invoice ID associated with this payment", required = true) @RequestParam Long invoiceId
    ) {
        try {
            log.info("Updating Razorpay payment status for orderId={}, paymentId={}, invoiceId={}",
                    orderId, paymentId, invoiceId);
            paymentService.updateRazorpayPaymentStatus(orderId, paymentId, invoiceId);
            log.info("Razorpay payment status updated successfully for orderId={}", orderId);
            return ResponseEntity.ok(Map.of(
                    "message", "Razorpay payment marked as SUCCESS"
            ));
        } catch (Exception e) {
            log.error("Error updating Razorpay payment status for orderId={}: {}", orderId, e.getMessage(), e);
            return ResponseEntity.status(500)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // ========================= PAY INVOICE IN CASH =========================

    @Operation(
            summary = "Pay Invoice in Cash",
            description = "Marks an invoice as paid in cash by updating its payment status. " +
                    "This API is used for offline transactions where cash is received directly. " +
                    "Accessible by ADMIN, MANAGER, and ACCOUNTANT roles."
    )

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','ACCOUNTANT')")
    @PostMapping("/pay-cash/{invoiceId}")
    public ResponseEntity<?> payCash(
            @Parameter(description = "Invoice ID to mark as paid in cash", required = true)
            @PathVariable Long invoiceId
    ) {
        try {
            log.info("Processing cash payment for invoiceId={}", invoiceId);
            paymentService.updateInvoicePaymentStatus(invoiceId, true);
            log.info("Invoice id={} marked as paid in cash successfully", invoiceId);
            return ResponseEntity.ok(Map.of(
                    "message", "Invoice paid in cash and marked as SUCCESS"
            ));
        } catch (Exception e) {
            log.error("Error processing cash payment for invoiceId={}: {}", invoiceId, e.getMessage(), e);
            return ResponseEntity.status(500)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
