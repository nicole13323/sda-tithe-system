package com.sda.tithe.service;

import com.sda.tithe.dto.Dtos.*;
import com.sda.tithe.exception.ApiException;
import com.sda.tithe.model.*;
import com.sda.tithe.repository.*;
import com.sda.tithe.security.AuthUser;
import com.sda.tithe.util.Phones;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.UUID;

@Service
public class TitheService {
    private final TitheRepository tithes;
    private final MemberRepository members;
    private final TitheManagerRepository managers;
    private final PaymentGateway gateway;

    public TitheService(TitheRepository tithes, MemberRepository members,
                        TitheManagerRepository managers, PaymentGateway gateway) {
        this.tithes = tithes; this.members = members; this.managers = managers; this.gateway = gateway;
    }

    // ---------- mapping ----------
    public static TitheDto toDto(Tithe t) {
        boolean byMember = t.getMember() != null;
        return new TitheDto(t.getId(), t.getAmount(), t.getMethod(), t.getStatus(), t.getPaymentDate(),
                t.getReceiptNumber(), t.getPayerType(),
                byMember ? t.getMember().getId() : null,
                byMember ? t.getMember().getFullName() : (t.getManager() != null ? t.getManager().getName() : "-"),
                t.getChurch() != null ? t.getChurch().getName() : "-",
                t.getRecordedBy());
    }

    /** weekly = since Monday, monthly = since the 1st, yearly = since 1 Jan, otherwise everything. */
    public static LocalDateTime periodStart(String period) {
        LocalDate today = LocalDate.now();
        if (period == null) return LocalDate.of(2000, 1, 1).atStartOfDay();
        return switch (period.toLowerCase()) {
            case "weekly" -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
            case "monthly" -> today.withDayOfMonth(1).atStartOfDay();
            case "yearly" -> today.withDayOfYear(1).atStartOfDay();
            case "all" -> LocalDate.of(2000, 1, 1).atStartOfDay();
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "PERIOD_INVALID");
        };
    }

    private static String newReceiptNumber() {
        return "SDA-" + LocalDate.now().toString().replace("-", "") + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    // ---------- member pays (non-cash) ----------
    @Transactional
    public TitheDto pay(AuthUser user, TithePayRequest req) {
        Member m = members.findById(user.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND"));
        PaymentGateway.Result r = charge(req);

        Tithe t = new Tithe();
        t.setAmount(req.amount());
        t.setMethod(req.method());
        t.setPayerType(PayerType.MEMBER);
        t.setMember(m);
        t.setChurch(m.getChurch());
        t.setRecordedBy(m.getFullName());
        t.setPaymentReference(r.reference());
        t.setReceiptNumber(newReceiptNumber());
        return toDto(tithes.save(t));
    }

    // ---------- manager records cash for a member ----------
    @Transactional
    public TitheDto recordCash(AuthUser manager, CashRequest req) {
        Member m = members.findById(req.memberId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND"));
        Tithe t = new Tithe();
        t.setAmount(req.amount());
        t.setMethod(PaymentMethod.CASH);
        t.setPayerType(PayerType.MEMBER);
        t.setMember(m);
        t.setChurch(m.getChurch());
        t.setRecordedBy(manager.name());
        t.setReceiptNumber(newReceiptNumber());
        return toDto(tithes.save(t));
    }

    // ---------- manager pays own tithe ----------
    @Transactional
    public TitheDto payManagerTithe(AuthUser user, TithePayRequest req) {
        TitheManager mgr = managers.findById(user.id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MANAGER_NOT_FOUND"));
        PaymentGateway.Result r = charge(req);

        Tithe t = new Tithe();
        t.setAmount(req.amount());
        t.setMethod(req.method());
        t.setPayerType(PayerType.MANAGER);
        t.setManager(mgr);
        t.setRecordedBy(mgr.getName());
        t.setPaymentReference(r.reference());
        t.setReceiptNumber(newReceiptNumber());
        return toDto(tithes.save(t));
    }

    private PaymentGateway.Result charge(TithePayRequest req) {
        if (req.method() == PaymentMethod.CASH)
            throw new ApiException(HttpStatus.BAD_REQUEST, "CASH_NOT_ALLOWED");
        if ((req.method() == PaymentMethod.MOMO || req.method() == PaymentMethod.AIRTEL)
                && !Phones.isValid(req.payerPhone()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAYER_PHONE_INVALID");
        PaymentGateway.Result r = gateway.charge(req.method(), req.amount(), req.payerPhone());
        if (!r.success()) throw new ApiException(HttpStatus.PAYMENT_REQUIRED, "PAYMENT_FAILED");
        return r;
    }

    // ---------- history ----------
    @Transactional(readOnly = true)
    public List<TitheDto> my(AuthUser user) {
        return tithes.findByMemberIdOrderByPaymentDateDesc(user.id()).stream().map(TitheService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TitheDto> forChurch(AuthUser user, String period) {
        return tithes.findByChurchIdAndPaymentDateGreaterThanEqualOrderByPaymentDateDesc(user.id(), periodStart(period))
                .stream().map(TitheService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TitheDto> all(String period) {
        return tithes.findByPaymentDateGreaterThanEqualOrderByPaymentDateDesc(periodStart(period))
                .stream().map(TitheService::toDto).toList();
    }

    // ---------- receipt ----------
    @Transactional(readOnly = true)
    public ReceiptDto receipt(AuthUser user, Long id) {
        Tithe t = tithes.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TITHE_NOT_FOUND"));
        boolean allowed = switch (user.role()) {
            case "MANAGER" -> true;
            case "CHURCH" -> t.getChurch() != null && t.getChurch().getId().equals(user.id());
            case "MEMBER" -> t.getMember() != null && t.getMember().getId().equals(user.id());
            default -> false;
        };
        if (!allowed) throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN");
        TitheDto d = toDto(t);
        return new ReceiptDto(d.receiptNumber(), d.paymentDate(), d.payerName(), d.churchName(),
                d.amount(), "RWF", d.method(), d.recordedBy(), d.status());
    }
}
