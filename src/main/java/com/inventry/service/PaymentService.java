package com.inventry.service;

import java.util.Map;

public interface PaymentService {
    Map<String, Object> createRazorpayOrder(Long amount, String currency, String receipt) throws Exception;
    void updateInvoicePaymentStatus(Long invoiceId, boolean success);
    void updateRazorpayPaymentStatus(String orderId, String paymentId, Long invoiceId);
}

