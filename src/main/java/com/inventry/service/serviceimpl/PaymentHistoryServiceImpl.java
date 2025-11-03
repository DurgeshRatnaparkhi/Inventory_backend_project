package com.inventry.service.serviceimpl;

import com.inventry.model.PaymentHistory;
import com.inventry.repository.PaymentHistoryRepository;
import com.inventry.service.PaymentHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentHistoryServiceImpl implements PaymentHistoryService {

    private final PaymentHistoryRepository paymentHistoryRepository;

    @Override
    public void save(PaymentHistory paymentHistory) {
        paymentHistoryRepository.save(paymentHistory);
    }

    @Override
    public List<PaymentHistory> getAll() {
        return paymentHistoryRepository.findAll();
    }

    @Override
    public Optional<PaymentHistory> findByOrderId(String orderId) {
        return paymentHistoryRepository.findByOrderId(orderId);
    }

    @Override
    public Optional<PaymentHistory> findByInvoiceId(Long invoiceId) {
        return paymentHistoryRepository.findFirstByInvoiceId(invoiceId);
    }
}
