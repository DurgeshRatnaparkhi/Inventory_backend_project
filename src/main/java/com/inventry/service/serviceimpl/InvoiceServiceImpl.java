package com.inventry.service.serviceimpl;

import com.inventry.dto.InvoiceDto;
import com.inventry.dto.InvoiceProductDto;
import com.inventry.model.SalesInvoice;
import com.inventry.model.SalesOrder;
import com.inventry.repository.SalesInvoiceRepository;
import com.inventry.repository.SalesOrderRepository;
import com.inventry.service.EmailService;
import com.inventry.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {

    private final SalesOrderRepository salesOrderRepository;
    private final SalesInvoiceRepository salesInvoiceRepository;
    private final EmailService emailService;

    @Override
    @Transactional
    public InvoiceDto createSalesInvoice(Long orderId) {
        // Fetch the sales order by ID or throw exception if not found
        SalesOrder order = salesOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Create and calculate totals for the new sales invoice
        SalesInvoice invoice = SalesInvoice.builder()
                .salesOrder(order)
                .subtotal(order.getItems().stream()
                        .mapToDouble(i -> i.getQuantity() * i.getProduct().getPrice())
                        .sum())
                .tax(order.getItems().stream()
                        .mapToDouble(i -> i.getQuantity() * i.getProduct().getPrice() * 0.18)
                        .sum())
                .grandTotal(order.getItems().stream()
                        .mapToDouble(i -> i.getQuantity() * i.getProduct().getPrice() * 1.18)
                        .sum())
                .build();

        // Generate a unique invoice number using count from repository
        Long count = salesInvoiceRepository.count() + 1;
        String invoiceNumber = "INV-" + String.format("%05d", count);
        invoice.setInvoiceNo(invoiceNumber);

        // Save invoice to database
        salesInvoiceRepository.save(invoice);

        // Return invoice details as DTO
        return convertToDto(invoice);
    }

    @Override
    public InvoiceDto getSalesInvoiceByOrderId(Long orderId) {
        // Fetch the invoice by order ID or throw exception if not found
        SalesInvoice invoice = salesInvoiceRepository.findBySalesOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        return convertToDto(invoice);
    }

    /** Plain email (without PDF attachment) */
    @Override
    public void sendSalesInvoiceEmail(Long orderId, String toEmail) {
        // Fetch invoice based on order ID or throw exception if not found
        SalesInvoice invoice = salesInvoiceRepository.findBySalesOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        // Generate invoice PDF document as byte array
        byte[] pdfBytes = generateInvoicePdf(invoice);

        // Send invoice email with attached PDF file
        emailService.sendInvoiceEmailWithAttachment(invoice, toEmail, pdfBytes);
    }

    // Convert SalesInvoice entity into InvoiceDto with nested product details
    private InvoiceDto convertToDto(SalesInvoice invoice) {
        InvoiceDto dto = new InvoiceDto();
        dto.setId(invoice.getId());
        dto.setInvoiceNo(invoice.getInvoiceNo());
        dto.setOrderId(invoice.getSalesOrder().getId());
        dto.setOrderNo(invoice.getSalesOrder().getOrderNo());
        dto.setCustomerName(invoice.getSalesOrder().getCustomer().getName());
        dto.setCustomerEmail(invoice.getSalesOrder().getCustomer().getEmail());
        dto.setSubtotal(invoice.getSubtotal());
        dto.setTax(invoice.getTax());
        dto.setGrandTotal(invoice.getGrandTotal());
        dto.setPaymentStatus(invoice.getPaymentStatus().name());
        dto.setCreatedAt(invoice.getCreatedAt());

        // Map each product in order items to InvoiceProductDto
        List<InvoiceProductDto> products = invoice.getSalesOrder().getItems().stream().map(i -> {
            InvoiceProductDto p = new InvoiceProductDto();
            p.setProductId(i.getProduct().getId());
            p.setProductName(i.getProduct().getName());
            p.setQuantity(i.getQuantity());
            p.setUnitPrice(i.getProduct().getPrice());
            p.setTotalAmount(i.getQuantity() * i.getProduct().getPrice());
            return p;
        }).toList();

        dto.setProducts(products);
        return dto;
    }

    // Generate invoice PDF using iText library
    private byte[] generateInvoicePdf(SalesInvoice invoice) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // Create a new PDF document with A4 page size and margins
            com.itextpdf.text.Document document = new com.itextpdf.text.Document(com.itextpdf.text.PageSize.A4, 36, 36, 36, 36);
            com.itextpdf.text.pdf.PdfWriter.getInstance(document, out);
            document.open();

            // Define fonts for different sections
            com.itextpdf.text.Font normalFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 11);
            com.itextpdf.text.Font boldFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD);
            com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 16, com.itextpdf.text.Font.BOLD);

            // Add header separator line
            document.add(new com.itextpdf.text.Paragraph("---------------------------------------------------------------------------------------------------------------------------------", normalFont));

            // Add company name and title
            com.itextpdf.text.Paragraph company = new com.itextpdf.text.Paragraph("INVENTRY", titleFont);
            company.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            document.add(company);

            // Add invoice title
            com.itextpdf.text.Paragraph invoiceTitle = new com.itextpdf.text.Paragraph(
                    "SALES INVOICE (INVOICE NO: " + invoice.getInvoiceNo() + ")", normalFont
            );
            invoiceTitle.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            document.add(invoiceTitle);

            // Add another separator
            document.add(new com.itextpdf.text.Paragraph("---------------------------------------------------------------------------------------------------------------------------------", normalFont));

            // Add invoice details (customer, date, etc.)
            document.add(new com.itextpdf.text.Paragraph("Invoice No: " + invoice.getInvoiceNo(), normalFont));
            document.add(new com.itextpdf.text.Paragraph("Customer: " + invoice.getSalesOrder().getCustomer().getName(), normalFont));
            document.add(new com.itextpdf.text.Paragraph("Customer Email: " + invoice.getSalesOrder().getCustomer().getEmail(), normalFont));
            document.add(new com.itextpdf.text.Paragraph("Date: " + invoice.getCreatedAt(), normalFont));

            // Add section for items
            document.add(new com.itextpdf.text.Paragraph("Items:", boldFont));

            // Add header row for product details
            String header = String.format("%-35s %-32s %-31s %-31s", "Product", "Qty", "Price", "Total");
            document.add(new com.itextpdf.text.Paragraph(header, boldFont));

            // Loop through each product and add its details
            for (var item : invoice.getSalesOrder().getItems()) {
                String line = String.format("%-35s %-35d %-35.2f %-35.2f",
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getProduct().getPrice(),
                        item.getQuantity() * item.getProduct().getPrice()
                );
                document.add(new com.itextpdf.text.Paragraph(line, normalFont));
            }

            // Add line separator before totals
            document.add(new com.itextpdf.text.Paragraph("---------------------------------------------------------------------------------------------------------------------------------", normalFont));

            float rightIndent = 95f;

            // Add subtotal
            com.itextpdf.text.Paragraph subtotal = new com.itextpdf.text.Paragraph(
                    "Subtotal: " + String.format("%.2f", invoice.getSubtotal()), normalFont
            );
            subtotal.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            subtotal.setIndentationRight(rightIndent);
            document.add(subtotal);

            // Add tax
            com.itextpdf.text.Paragraph tax = new com.itextpdf.text.Paragraph(
                    "Tax(18%): " + String.format("%.2f", invoice.getTax()), normalFont
            );
            tax.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            tax.setIndentationRight(rightIndent);
            document.add(tax);

            // Add separator before grand total
            document.add(new com.itextpdf.text.Paragraph(
                    "---------------------------------------------------------------------------------------------------------------------------------", normalFont));

            // Add grand total
            com.itextpdf.text.Paragraph grandTotal = new com.itextpdf.text.Paragraph(
                    "Grand Total: " + String.format("%.2f", invoice.getGrandTotal()), normalFont
            );
            grandTotal.setAlignment(com.itextpdf.text.Element.ALIGN_RIGHT);
            grandTotal.setIndentationRight(rightIndent);
            document.add(grandTotal);

            // Add separator before payment status
            document.add(new com.itextpdf.text.Paragraph(
                    "---------------------------------------------------------------------------------------------------------------------------------", normalFont));

            // Add payment status in the center
            com.itextpdf.text.Paragraph paymentStatus = new com.itextpdf.text.Paragraph(
                    "Payment Status: " + invoice.getPaymentStatus(), normalFont
            );
            paymentStatus.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
            document.add(paymentStatus);

            // Add closing separator
            document.add(new com.itextpdf.text.Paragraph(
                    "---------------------------------------------------------------------------------------------------------------------------------", normalFont));

            // Close the document and return byte array
            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            e.printStackTrace(); // Log exception stack trace for debugging
            throw new RuntimeException("Failed to generate invoice PDF", e);
        }
    }
}
