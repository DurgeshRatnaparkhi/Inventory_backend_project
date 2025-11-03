package com.inventry.controller;

import com.inventry.dto.InvoiceDto;
import com.inventry.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller class that handles all invoice-related REST API requests.
 * This includes fetching, creating, and emailing sales invoices.
 */
@Tag(
        name = "Invoice Management",
        description = "APIs for managing sales invoices, including creation, retrieval, and sending invoices via email. " +
                "Accessible by ADMIN, SALES, and MANAGER roles."
)
@RestController
@RequestMapping("/api") // Base URL for all endpoints in this controller
@RequiredArgsConstructor // Lombok annotation to generate a constructor for all final fields
@Log4j2
public class InvoiceController {

    // Injecting the InvoiceService dependency using constructor injection
    private final InvoiceService invoiceService;

    // ========================= FETCH INVOICE BY ORDER ID =========================

    /**
     * Endpoint to fetch an invoice based on the order ID.
     * Accessible only by users with roles: ADMIN, SALES, or MANAGER.
     *
     * @param orderId the ID of the order whose invoice is to be fetched
     * @return ResponseEntity containing the InvoiceDto
     */
    @Operation(
            summary = "Fetch Invoice by Order ID",
            description = "Retrieves a sales invoice based on the provided Order ID. " +
                    "Accessible by ADMIN, SALES, and MANAGER roles."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice retrieved successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InvoiceDto.class))),
            @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Invoice not found"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasAnyRole('ADMIN','SALES','MANAGER')")
    @GetMapping("/orders/{orderId}/invoice")
    public ResponseEntity<InvoiceDto> getInvoice(
            @Parameter(description = "Order ID for which to retrieve the invoice", required = true)
            @PathVariable Long orderId
    ) {
        log.info("Fetching invoice for orderId={}", orderId);
        return ResponseEntity.ok(invoiceService.getSalesInvoiceByOrderId(orderId));
    }

    // ========================= SEND INVOICE EMAIL =========================

    /**
     * Endpoint to send the invoice email to a given address.
     * Accessible only by users with roles: ADMIN, SALES, or MANAGER.
     *
     * @param orderId the ID of the order for which the invoice is sent
     * @param email   the recipient email address
     * @return ResponseEntity confirming that the email was sent successfully
     */
    @Operation(
            summary = "Send Invoice Email",
            description = "Sends the sales invoice for a given order to the specified email address. " +
                    "Accessible by ADMIN, SALES, and MANAGER roles."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice email sent successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid email or order ID"),
            @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions"),
            @ApiResponse(responseCode = "500", description = "Error while sending invoice email")
    })
    @PreAuthorize("hasAnyRole('ADMIN','SALES','MANAGER')")
    @PostMapping("/orders/{orderId}/invoice/send")
    public ResponseEntity<String> sendInvoiceEmail(
            @Parameter(description = "Order ID of the invoice to be sent", required = true)
            @PathVariable Long orderId,
            @Parameter(description = "Recipient email address", required = true)
            @RequestParam String email
    ) {
        log.info("Sending invoice email for orderId={} to {}", orderId, email);
        invoiceService.sendSalesInvoiceEmail(orderId, email);
        log.info("Invoice email successfully sent to {}", email);
        return ResponseEntity.ok("Invoice sent successfully to " + email);
    }

    /*
     * Optional endpoint (currently commented out) to send invoice email with a PDF attachment.
     * This can be used if you want to include a generated PDF in the email.
     * Uncomment this section if the feature is needed.
     */
//    @Operation(
//            summary = "Send Invoice Email with PDF Attachment",
//            description = "Sends the sales invoice for a given order as a PDF attachment to the specified email. " +
//                    "Accessible by ADMIN, SALES, and MANAGER roles."
//    )
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200", description = "Invoice email with PDF sent successfully"),
//            @ApiResponse(responseCode = "400", description = "Invalid input or file"),
//            @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions"),
//            @ApiResponse(responseCode = "500", description = "Error while sending invoice email with attachment")
//    })
//    @PreAuthorize("hasAnyRole('ADMIN','SALES','MANAGER')")
//    @PostMapping("/orders/{orderId}/invoice/send/with-pdf")
//    public ResponseEntity<String> sendInvoiceWithPdf(
//            @Parameter(description = "Order ID for which the invoice is sent", required = true)
//            @PathVariable Long orderId,
//            @Parameter(description = "Recipient email address", required = true)
//            @RequestParam String email,
//            @Parameter(description = "PDF file attachment", required = true)
//            @RequestParam MultipartFile file
//    ) throws MessagingException, IOException {
//        log.info("Sending invoice with PDF attachment for orderId={} to {}", orderId, email);
//        invoiceService.sendSalesInvoiceEmailWithAttachment(orderId, email, file);
//        log.info("Invoice with PDF successfully sent to {}", email);
//        return ResponseEntity.ok("Invoice sent successfully to " + email + " with PDF attachment");
//    }

    // ========================= CREATE NEW INVOICE =========================

    /**
     * Endpoint to create a new sales invoice for a given order.
     * Accessible only by users with roles: ADMIN, SALES, or MANAGER.
     *
     * @param orderId the ID of the order for which the invoice is created
     * @return ResponseEntity containing the newly created InvoiceDto
     */
    @Operation(
            summary = "Create New Invoice",
            description = "Generates and saves a new sales invoice for the specified Order ID. " +
                    "Accessible by ADMIN, SALES, and MANAGER roles."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = InvoiceDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid order ID or missing data"),
            @ApiResponse(responseCode = "403", description = "Access denied - insufficient permissions"),
            @ApiResponse(responseCode = "500", description = "Internal server error while creating invoice")
    })
    @PreAuthorize("hasAnyRole('ADMIN','SALES','MANAGER')")
    @PostMapping("/orders/{orderId}/invoice/create")
    public ResponseEntity<InvoiceDto> createInvoice(
            @Parameter(description = "Order ID for which to generate a new invoice", required = true)
            @PathVariable Long orderId
    ) {
        log.info("Creating new invoice for orderId={}", orderId);
        return ResponseEntity.ok(invoiceService.createSalesInvoice(orderId));
    }
}
