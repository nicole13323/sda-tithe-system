package com.sda.tithe.service;

import com.sda.tithe.model.PaymentMethod;
import java.math.BigDecimal;

/** Swap the simulated implementation for a real MTN MoMo / Airtel / card gateway later. */
public interface PaymentGateway {
    record Result(boolean success, String reference) {}
    Result charge(PaymentMethod method, BigDecimal amount, String payerPhone);
}
