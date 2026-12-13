package com.sda.tithe;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.model.PaymentMethod;
import com.sda.tithe.service.SimulatedPaymentGateway;
import com.sda.tithe.service.PaymentGateway;
import com.sda.tithe.util.Phones;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test void validMemberRequestPasses() {
        var req = new MemberRequest("Uwase Marie", "0788123456", "marie@mail.com", "secret1", 1L, "rw");
        assertTrue(validator.validate(req).isEmpty());
    }

    @Test void invalidPhoneIsRejected() {
        var req = new MemberRequest("Uwase Marie", "12345", null, "secret1", 1L, "en");
        var v = validator.validate(req);
        assertEquals("PHONE_INVALID", v.iterator().next().getMessage());
    }

    @Test void shortPasswordIsRejected() {
        var req = new MemberRequest("Uwase Marie", "0788123456", null, "123", 1L, "en");
        assertEquals("PASSWORD_TOO_SHORT", validator.validate(req).iterator().next().getMessage());
    }

    @Test void invalidEmailAndLanguageAreRejected() {
        var req = new MemberRequest("A", "0788123456", "not-an-email", "secret1", 1L, "de");
        assertEquals(2, validator.validate(req).size());
    }

    @Test void negativeOrZeroAmountIsRejected() {
        var req = new TithePayRequest(new BigDecimal("-5"), PaymentMethod.MOMO, "0788123456");
        assertEquals("AMOUNT_TOO_SMALL", validator.validate(req).iterator().next().getMessage());
    }

    @Test void missingMethodIsRejected() {
        var req = new TithePayRequest(new BigDecimal("1000"), null, null);
        assertEquals("METHOD_REQUIRED", validator.validate(req).iterator().next().getMessage());
    }

    @Test void phoneNormalisation() {
        assertEquals("0788123456", Phones.normalize("+250 788 123 456"));
        assertEquals("0788123456", Phones.normalize("250788123456"));
        assertEquals("0788123456", Phones.normalize("788123456"));
        assertFalse(Phones.isValid("0688123456"));
    }

    @Test void gatewayFailsForDemoFailureNumber() {
        PaymentGateway gw = new SimulatedPaymentGateway();
        assertFalse(gw.charge(PaymentMethod.MOMO, BigDecimal.TEN, "0780000000").success());
        assertTrue(gw.charge(PaymentMethod.MOMO, BigDecimal.TEN, "0788123456").success());
    }
}
