package com.inventry.controller;

import com.inventry.model.InvoiceItem;
import com.inventry.model.PurchaseInvoice;
import com.inventry.model.Supplier;
import com.inventry.service.EmailService;
import com.inventry.service.PurchaseInvoiceService;
import com.inventry.repository.SupplierRepository;

import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Controller responsible for managing Purchase Invoices.
 * Handles endpoints for creating, retrieving, emailing, and PDF-generating purchase invoices.
 */
@RestController
@RequestMapping("/api/invoices/purchase") // Base endpoint path for all purchase invoice operations
@RequiredArgsConstructor// Lombok annotation for automatic constructor generation for final fields
@Tag(
        name = "Purchase Invoice Management",
        description = "APIs for creating, viewing, generating PDFs, and emailing purchase invoices."
)
public class PurchaseInvoiceController {

    // ===== Dependencies =====
    private final PurchaseInvoiceService service;         // Business logic for purchase invoices
    private final EmailService emailService;              // Email sending service
    private final SupplierRepository supplierRepository;  // Repository for supplier lookup


    /**
     * Create a new Purchase Invoice.
     * - Automatically sets supplier contact if found in the database.
     * - If invoice is addressed to admin, sets default admin name & email.
     *
     * @param invoice PurchaseInvoice object from request body
     * @return Created PurchaseInvoice wrapped in ResponseEntity
     */
    @Operation(
            summary = "Create a new Purchase Invoice",
            description = "Creates a new purchase invoice and auto-fills supplier contact if found in the database. " +
                    "If addressed to admin, assigns default name and email.",
            requestBody = @RequestBody(
                    description = "PurchaseInvoice object containing supplier name, contact, items, and total details.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = PurchaseInvoice.class))
            )
    )

    @PostMapping
    public ResponseEntity<PurchaseInvoice> createInvoice(@org.springframework.web.bind.annotation.RequestBody PurchaseInvoice invoice) {
        // Retrieve supplier by name and auto-fill contact if available
        Supplier supplier = supplierRepository.findByName(invoice.getSupplierName());
        if (supplier != null && supplier.getPhone() != null) {
            invoice.setSupplierContact(supplier.getPhone());
        } else {
            invoice.setSupplierContact("N/A");
        }

        // If sent to admin, assign default name and email
        if ("Admin".equalsIgnoreCase(invoice.getSentTo())) {
            invoice.setSentTo("System Administrator");
            invoice.setAdminEmail("admin@example.com");
        }

        // Create invoice via service and return as response
        return ResponseEntity.ok(service.createInvoice(invoice));
    }


    /**
     * Get all purchase invoices.
     *
     * @return List of all PurchaseInvoice records
     */
    @Operation(
            summary = "Get all Purchase Invoices",
            description = "Retrieves all purchase invoices with optional pagination and search filter."
    )

    @GetMapping
    public ResponseEntity<Page<PurchaseInvoice>> getAllInvoices(
            @Parameter(description = "Page number for pagination (default: 0)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of records per page (default: 10)") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Search keyword to filter invoices by supplier or invoice number") @RequestParam(defaultValue = "") String search) {

        Page<PurchaseInvoice> invoices = service.getAllInvoices(page, size, search);
        return ResponseEntity.ok(invoices);
    }


    /**
     * Retrieve a single purchase invoice by its ID.
     *
     * @param id Purchase Invoice ID
     * @return PurchaseInvoice object wrapped in ResponseEntity
     */
    @Operation(
            summary = "Get Purchase Invoice by ID",
            description = "Retrieves a specific purchase invoice using its unique ID."
    )

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseInvoice> getInvoiceById(
            @Parameter(name = "id", description = "Purchase Invoice ID to retrieve", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getInvoiceById(id));
    }


    /**
     * Generate a PDF version of a Purchase Invoice.
     * Internally calls generateInvoicePdf() method.
     *
     * @param id Purchase Invoice ID
     * @return Byte array of generated PDF file
     */
    @Operation(
            summary = "Generate Purchase Invoice PDF",
            description = "Generates and returns a downloadable PDF version of the purchase invoice for the given ID."
    )

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> generatePdf(
            @Parameter(name = "id", description = "Purchase Invoice ID to generate PDF for", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(generateInvoicePdf(id));
    }


    /**
     * Send a Purchase Invoice email with PDF attachment.
     *
     * @param id ID of the Purchase Invoice to send
     * @return Success or failure message
     */
    @Operation(
            summary = "Send Purchase Invoice Email",
            description = "Sends a purchase invoice email with a generated PDF attachment to the specified admin email."
    )

    @PostMapping("/{id}/send-email")
    public ResponseEntity<String> sendInvoiceEmail(
            @Parameter(name = "id", description = "Purchase Invoice ID to email", required = true)
            @PathVariable Long id) {
        try {
            // Retrieve the invoice details by ID
            PurchaseInvoice invoice = service.getInvoiceById(id);
            if (invoice == null) return ResponseEntity.notFound().build();

            // Ensure supplier contact is filled before sending
            Supplier supplier = supplierRepository.findByName(invoice.getSupplierName());
            if (supplier != null && supplier.getPhone() != null) {
                invoice.setSupplierContact(supplier.getPhone());
            }

            // Generate the PDF for the invoice
            byte[] pdfBytes = generateInvoicePdf(id);

            // Send email to admin or fallback email with attached PDF
            emailService.sendPurchaseInvoiceEmailWithAttachment(
                    invoice,
                    invoice.getAdminEmail() != null ? invoice.getAdminEmail() : "admin@example.com",
                    pdfBytes
            );

            return ResponseEntity.ok("Purchase Invoice email sent successfully!");
        } catch (Exception e) {
            // Handle exceptions gracefully and log them
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to send email: " + e.getMessage());
        }
    }


    /**
     * Generates a Purchase Invoice PDF document dynamically using iText.
     * - Includes supplier/admin details and itemized table.
     * - Aligns totals to the right.
     *
     * @param id Purchase Invoice ID
     * @return Byte array of generated PDF
     */
    private byte[] generateInvoicePdf(Long id) {
        try {
            // Fetch invoice from service
            PurchaseInvoice invoice = service.getInvoiceById(id);

            // Ensure supplier contact is filled
            if (invoice.getSupplierContact() == null || invoice.getSupplierContact().equals("N/A")) {
                Supplier supplier = supplierRepository.findByName(invoice.getSupplierName());
                if (supplier != null && supplier.getPhone() != null) {
                    invoice.setSupplierContact(supplier.getPhone());
                }
            }

            // Prepare PDF in memory (no file saved)
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // ===== HEADER =====
            document.add(new Paragraph("INVENTRY")
                    .setBold()
                    .setFontSize(16)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("PURCHASE INVOICE (INVOICE NO: " + invoice.getInvoiceNo() + ")")
                    .setBold()
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("-------------------------------------------------------------------------------------------------------------------------------"));

            // ===== SUPPLIER & ADMIN INFO =====
            document.add(new Paragraph("Invoice No: " + invoice.getInvoiceNo()));
            document.add(new Paragraph("Supplier: " + invoice.getSupplierName()));
            document.add(new Paragraph("Supplier Contact: " +
                    (invoice.getSupplierContact() != null ? invoice.getSupplierContact() : "N/A")));
            document.add(new Paragraph("Admin Name: " + invoice.getSentTo()));
            document.add(new Paragraph("Admin Email: " +
                    (invoice.getAdminEmail() != null ? invoice.getAdminEmail() : "N/A")));
            document.add(new Paragraph("Date: " + invoice.getDate()));

            // Add spacing and section title for items
            document.add(new Paragraph("\nItems:").setBold());
            document.add(new Paragraph(" "));

            // ===== ITEMS TABLE =====
            float[] columnWidths = {200F, 80F, 100F, 100F};
            Table table = new Table(columnWidths);
            table.useAllAvailableWidth();
            table.addHeaderCell("Product");
            table.addHeaderCell("Qty");
            table.addHeaderCell("Price");
            table.addHeaderCell("Total");

            // Populate item rows if available
            if (invoice.getItems() != null && !invoice.getItems().isEmpty()) {
                for (InvoiceItem item : invoice.getItems()) {
                    table.addCell(item.getProductName());
                    table.addCell(String.valueOf(item.getQuantity()));
                    table.addCell(String.format("%.2f", item.getPrice()));
                    table.addCell(String.format("%.2f", item.getTotal()));
                }
            } else {
                // Add placeholder row if no items exist
                table.addCell("No items available");
                table.addCell("");
                table.addCell("");
                table.addCell("");
            }

            // Add table and divider
            document.add(table);
            document.add(new Paragraph("--------------------------------------------------------------------------------------------------------------------------------"));

            // ===== TOTALS (Right-aligned) =====
            double subtotal = invoice.getSubtotal() != null ? invoice.getSubtotal() : 0.0;
            double tax = invoice.getTax() != null ? invoice.getTax() : 0.0;
            double grandTotal = invoice.getGrandTotal() != null ? invoice.getGrandTotal() : 0.0;

            document.add(new Paragraph(String.format("Subtotal: %.2f", subtotal))
                    .setTextAlignment(TextAlignment.RIGHT));
            document.add(new Paragraph(String.format("Tax(12%%): %.2f", tax))
                    .setTextAlignment(TextAlignment.RIGHT));
            document.add(new Paragraph(String.format("Grand Total: %.2f", grandTotal))
                    .setBold()
                    .setTextAlignment(TextAlignment.RIGHT));

            // Add payment status
            document.add(new Paragraph("--------------------------------------------------------------------------------------------------------------------------------"));
            document.add(new Paragraph("Payment Status: " +
                    (invoice.getPaymentStatus() != null ? invoice.getPaymentStatus() : "N/A"))
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER));

            // Finalize and return PDF as byte array
            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            // If PDF creation fails, throw runtime exception
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }
}
