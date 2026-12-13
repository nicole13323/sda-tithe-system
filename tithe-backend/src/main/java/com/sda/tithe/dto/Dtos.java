package com.sda.tithe.dto;

import com.sda.tithe.model.*;
import com.sda.tithe.util.Phones;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class Dtos {
    private Dtos() {}

    // ---- auth ----
    public record LoginRequest(
            @NotBlank(message = "ROLE_REQUIRED") String role,
            @NotBlank(message = "IDENTIFIER_REQUIRED") String identifier,
            @NotBlank(message = "PASSWORD_REQUIRED") String password) {}

    public record LoginResponse(String token, String role, Long id, String name, String language) {}

    // ---- church ----
    public record ChurchRequest(
            @NotBlank(message = "CHURCH_NAME_REQUIRED") String name,
            String district,
            String sector,
            @Size(min = 6, message = "PASSWORD_TOO_SHORT") String password) {}

    public record ChurchDto(Long id, String name, String district, String sector, LocalDateTime createdAt) {}

    public record ChurchOption(Long id, String name) {}

    // ---- member ----
    public record MemberRequest(
            @NotBlank(message = "FULL_NAME_REQUIRED") String fullName,
            @NotBlank(message = "PHONE_REQUIRED") @Pattern(regexp = Phones.REGEX, message = "PHONE_INVALID") String phone,
            @Email(message = "EMAIL_INVALID") String email,
            @Size(min = 6, message = "PASSWORD_TOO_SHORT") String password,
            Long churchId,
            @Pattern(regexp = "en|fr|rw|sw", message = "LANGUAGE_INVALID") String preferredLanguage) {}

    public record MemberDto(Long id, String fullName, String phone, String email,
                            Long churchId, String churchName, String preferredLanguage) {}

    // ---- tithe ----
    public record TithePayRequest(
            @NotNull(message = "AMOUNT_REQUIRED") @DecimalMin(value = "100", message = "AMOUNT_TOO_SMALL") BigDecimal amount,
            @NotNull(message = "METHOD_REQUIRED") PaymentMethod method,
            String payerPhone) {}

    public record CashRequest(
            @NotNull(message = "MEMBER_REQUIRED") Long memberId,
            @NotNull(message = "AMOUNT_REQUIRED") @DecimalMin(value = "100", message = "AMOUNT_TOO_SMALL") BigDecimal amount) {}

    public record TitheDto(Long id, BigDecimal amount, PaymentMethod method, PaymentStatus status,
                           LocalDateTime paymentDate, String receiptNumber, PayerType payerType,
                           Long memberId, String payerName, String churchName, String recordedBy) {}

    public record ReceiptDto(String receiptNumber, LocalDateTime date, String payerName, String churchName,
                             BigDecimal amount, String currency, PaymentMethod method,
                             String recordedBy, PaymentStatus status) {}
}
