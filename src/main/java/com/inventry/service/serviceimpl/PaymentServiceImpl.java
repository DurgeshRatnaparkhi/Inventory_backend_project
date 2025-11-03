package com.inventry.service.serviceimpl;

import com.inventry.enums.PaymentMode;
import com.inventry.enums.PaymentStatus;
import com.inventry.model.PaymentHistory;
import com.inventry.model.SalesInvoice;
import com.inventry.repository.SalesInvoiceRepository;
import com.inventry.service.PaymentHistoryService;
import com.inventry.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.annotation.PostConstruct;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final SalesInvoiceRepository invoiceRepository;
    private final PaymentHistoryService paymentHistoryService;
    private final String keyId;
    private final String keySecret;
    private RazorpayClient client;

    public PaymentServiceImpl(SalesInvoiceRepository invoiceRepository,
                              PaymentHistoryService paymentHistoryService,
                              @Value("${razorpay.key.id}") String keyId,
                              @Value("${razorpay.key.secret}") String keySecret) {
        this.invoiceRepository = invoiceRepository;
        this.paymentHistoryService = paymentHistoryService;
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    @PostConstruct
    public void init() throws RazorpayException {
        this.client = new RazorpayClient(keyId, keySecret);
    }

    // Create Razorpay order (only create PaymentHistory here)
    public Map<String, Object> createRazorpayOrder(Long amount, String currency, String receipt) throws RazorpayException {
        JSONObject options = new JSONObject();
        options.put("amount", amount);
        options.put("currency", currency);
        options.put("receipt", receipt);
        options.put("payment_capture", 1);

        Order order = client.orders.create(options);

        // Save initial payment history for ONLINE
        PaymentHistory history = PaymentHistory.builder()
                .orderId(order.get("id"))
                .invoiceNo(receipt)
                .paymentMode(PaymentMode.ONLINE)
                .amount(BigDecimal.valueOf(amount / 100.0))
                .status("CREATED")
                .remarks("Razorpay order created")
                .createdAt(Instant.now())
                .invoiceId(null)
                .build();
        paymentHistoryService.save(history);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.get("id"));
        response.put("amount", order.get("amount"));
        response.put("currency", order.get("currency"));
        response.put("receipt", order.get("receipt"));
        response.put("status", order.get("status"));
        return response;
    }

    // Update cash payment
    public void updateInvoicePaymentStatus(Long invoiceId, boolean success) {
        SalesInvoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + invoiceId));

        invoice.setPaymentStatus(success ? PaymentStatus.PAID : PaymentStatus.UNPAID);
        invoiceRepository.save(invoice);

//        // Get customer info
//        String customerName = invoice.getSalesOrder().getCustomerName();
//        String customerEmail = invoice.getSalesOrder().getCustomerEmail();

        // Save CASH payment
        PaymentHistory history = PaymentHistory.builder()
                .invoiceId(invoice.getId())
                .invoiceNo(invoice.getInvoiceNo())
//                .customerName(customerName)
//                .customerEmail(customerEmail)
                .amount(BigDecimal.valueOf(invoice.getGrandTotal()))
                .paymentMode(PaymentMode.CASH)
                .status(success ? "SUCCESS" : "FAILED")
                .remarks(success ? "Invoice paid in cash" : "Payment failed")
                .createdAt(Instant.now())
                .build();

        paymentHistoryService.save(history);
    }

    @Override
    public void updateRazorpayPaymentStatus(String orderId, String paymentId, Long invoiceId) {
        // Find the existing ONLINE payment history for this order
        PaymentHistory existingHistory = paymentHistoryService.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("No payment record found for order: " + orderId));

        // Update invoice info
        existingHistory.setInvoiceId(invoiceId);

        // Fetch invoice to get customer info and update status
        SalesInvoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + invoiceId));

//        existingHistory.setCustomerName(invoice.getSalesOrder().getCustomerName());
//        existingHistory.setCustomerEmail(invoice.getSalesOrder().getCustomerEmail());

        // Update payment info
        existingHistory.setPaymentId(paymentId);
        existingHistory.setStatus("SUCCESS");
        existingHistory.setRemarks("Razorpay payment successful");

        paymentHistoryService.save(existingHistory);

        // ✅ Update invoice status to PAID
        invoice.setPaymentStatus(PaymentStatus.PAID);
        invoiceRepository.save(invoice);

        System.out.println("Updated Razorpay payment for orderId=" + orderId + " and marked invoice " + invoiceId + " as PAID");
    }

}
