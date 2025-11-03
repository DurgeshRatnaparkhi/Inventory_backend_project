package com.inventry.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRazorpayOrderRequest {
    private Long invoiceId;
    private Long amount;      // amount in paise
    private String currency;  // "INR"
    private String receipt;   // unique receipt id
}
