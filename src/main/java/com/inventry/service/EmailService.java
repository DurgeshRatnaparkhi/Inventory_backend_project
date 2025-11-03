package com.inventry.service;

import com.inventry.model.SalesInvoice;
import com.inventry.model.PurchaseInvoice;

/**
 * Service interface for handling email-related operations.
 */
public interface EmailService {

    /** Sends an OTP email to the specified recipient. */
    void sendOtpEmail(String toEmail, String otp);

    /** Sends a simple text-based sales invoice email (no attachments). */
    void sendInvoiceEmail(SalesInvoice invoice, String toEmail);

    /** Sends a sales invoice email with a PDF attachment */
    void sendInvoiceEmailWithAttachment(SalesInvoice invoice, String toEmail, byte[] pdfBytes);

    /** Sends a purchase invoice email with a PDF attachment, including supplier contact */
    void sendPurchaseInvoiceEmailWithAttachment(PurchaseInvoice invoice, String toEmail, byte[] pdfBytes);
}
