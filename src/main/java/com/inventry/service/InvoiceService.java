package com.inventry.service;

import com.inventry.dto.InvoiceDto;
import jakarta.mail.MessagingException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface InvoiceService {

    // Generate a sales invoice for a given sales order ID
    InvoiceDto createSalesInvoice(Long orderId);

    // Retrieve the sales invoice for a given sales order ID
    InvoiceDto getSalesInvoiceByOrderId(Long orderId);

    // Send the sales invoice via email to the specified recipient
    void sendSalesInvoiceEmail(Long orderId, String toEmail);
}
