package com.inventry.service;

import com.inventry.model.PaymentHistory;
import java.util.List;
import java.util.Optional;

public interface PaymentHistoryService {
    void save(PaymentHistory paymentHistory);
    List<PaymentHistory> getAll();
    Optional<PaymentHistory> findByOrderId(String orderId);
    Optional<PaymentHistory> findByInvoiceId(Long invoiceId);
}
