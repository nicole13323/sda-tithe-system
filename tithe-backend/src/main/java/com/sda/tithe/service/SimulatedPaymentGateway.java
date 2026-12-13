package com.sda.tithe.service;

import com.sda.tithe.model.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/** Demo gateway: always succeeds, except when the payer phone ends with "0000" (to demo failure). */
@Component
public class SimulatedPaymentGateway implements PaymentGateway {
    @Override
    public Result charge(PaymentMethod method, BigDecimal amount, String payerPhone) {
        boolean fail = payerPhone != null && payerPhone.endsWith("0000");
        String ref = method.name() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Result(!fail, ref);
    }
}
