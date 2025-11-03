package com.inventry.service.serviceimpl;

import com.inventry.model.PurchaseInvoice;
import com.inventry.model.SalesInvoice;
import com.inventry.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.util.ByteArrayDataSource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ===== OTP Email =====
    @Override
    public void sendOtpEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Your OTP Code");
        message.setText("Your OTP is: " + otp);
        mailSender.send(message);
    }

    // ===== Sales Invoice Email (Text only) =====
    @Override
    public void sendInvoiceEmail(SalesInvoice invoice, String toEmail) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Invoice " + invoice.getInvoiceNo());
        message.setText("Dear " + invoice.getSalesOrder().getCustomer().getName()
                + ",\nYour invoice total is: ₹" + invoice.getGrandTotal());
        mailSender.send(message);
    }

    // ===== Sales Invoice with PDF attachment =====
    @Override
    public void sendInvoiceEmailWithAttachment(SalesInvoice invoice, String toEmail, byte[] pdfBytes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Invoice " + invoice.getInvoiceNo());
            helper.setText("Dear " + invoice.getSalesOrder().getCustomer().getName() +
                    ",\n\nPlease find attached your invoice.\n\nThank you!", false);

            ByteArrayDataSource dataSource = new ByteArrayDataSource(pdfBytes, "application/pdf");
            helper.addAttachment(invoice.getInvoiceNo() + ".pdf", dataSource);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send invoice email", e);
        }
    }

    // ===== Purchase Invoice with PDF attachment (includes Supplier Contact) =====
    @Override
    public void sendPurchaseInvoiceEmailWithAttachment(PurchaseInvoice invoice, String toEmail, byte[] pdfBytes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Purchase Invoice " + invoice.getInvoiceNo());

            String body = "Dear Admin,\n\n" +
                    "Please find attached the purchase invoice details below:\n\n" +
                    "Invoice No: " + invoice.getInvoiceNo() + "\n" +
                    "Supplier Name: " + invoice.getSupplierName() + "\n" +
                    "Supplier Contact: " +
                    (invoice.getSupplierContact() != null ? invoice.getSupplierContact() : "N/A") + "\n" +
                    "Total Amount: ₹" + invoice.getGrandTotal() + "\n\n" +
                    "Thank you,\nINVENTRY System";

            helper.setText(body, false);

            ByteArrayDataSource dataSource = new ByteArrayDataSource(pdfBytes, "application/pdf");
            helper.addAttachment(invoice.getInvoiceNo() + ".pdf", dataSource);

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send purchase invoice email", e);
        }
    }
}
