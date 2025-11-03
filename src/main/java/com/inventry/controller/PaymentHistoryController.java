package com.inventry.controller;

import com.inventry.model.PaymentHistory;
import com.inventry.service.PaymentHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Payment Management",
        description = "APIs for managing customer and supplier payments, tracking payment history, and verifying financial transactions (Admin & Manager)."
)
@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentHistoryController {

    private final PaymentHistoryService paymentHistoryService;

    @Operation(
            summary = "Fetch all payment history records",
            description = "Retrieves all payment transactions including incoming and outgoing payments. Accessible by Admin and Manager roles."
    )

    @GetMapping("/history")
    public ResponseEntity<List<PaymentHistory>> getAllHistory() {
        return ResponseEntity.ok(paymentHistoryService.getAll());
    }
}
