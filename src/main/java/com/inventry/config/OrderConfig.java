package com.inventry.config; // Make sure this matches your project structure

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OrderConfig {

    @Value("${order.cancel.allowedDays:1}") // default = 1 if not set
    private int cancelAllowedDays;

    public int getCancelAllowedDays() {
        return cancelAllowedDays;
    }
}

