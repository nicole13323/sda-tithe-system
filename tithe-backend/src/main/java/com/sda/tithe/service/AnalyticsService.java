package com.sda.tithe.service;

import com.sda.tithe.model.*;
import com.sda.tithe.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    private final TitheRepository tithes;
    private final MemberRepository members;
    private final ChurchRepository churches;

    public AnalyticsService(TitheRepository tithes, MemberRepository members, ChurchRepository churches) {
        this.tithes = tithes; this.members = members; this.churches = churches;
    }

    private static BigDecimal sum(Collection<Tithe> list) {
        return list.stream().map(Tithe::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static List<Tithe> since(List<Tithe> list, LocalDateTime from) {
        return list.stream().filter(t -> !t.getPaymentDate().isBefore(from)).toList();
    }

    private static Map<String, BigDecimal> byMethod(List<Tithe> list) {
        Map<String, BigDecimal> m = new LinkedHashMap<>();
        for (PaymentMethod pm : PaymentMethod.values()) m.put(pm.name(), BigDecimal.ZERO);
        list.forEach(t -> m.merge(t.getMethod().name(), t.getAmount(), BigDecimal::add));
        return m;
    }

    /** 12 entries: month 1..12 of the current year. */
    private static List<Map<String, Object>> monthlyTrend(List<Tithe> list) {
        int year = LocalDate.now().getYear();
        BigDecimal[] totals = new BigDecimal[12];
        Arrays.fill(totals, BigDecimal.ZERO);
        for (Tithe t : list)
            if (t.getPaymentDate().getYear() == year)
                totals[t.getPaymentDate().getMonthValue() - 1] = totals[t.getPaymentDate().getMonthValue() - 1].add(t.getAmount());
        List<Map<String, Object>> out = new ArrayList<>();
        for (int i = 0; i < 12; i++) out.add(Map.of("month", i + 1, "total", totals[i]));
        return out;
    }

    // ---------------- church ----------------
    @Transactional(readOnly = true)
    public Map<String, Object> church(Long churchId) {
        List<Tithe> all = tithes.findByChurchId(churchId);
        LocalDateTime week = TitheService.periodStart("weekly");
        LocalDateTime month = TitheService.periodStart("monthly");
        LocalDateTime year = TitheService.periodStart("yearly");
        List<Tithe> thisYear = since(all, year);
        List<Tithe> thisMonth = since(all, month);

        Map<Long, BigDecimal> perMember = new HashMap<>();
        Map<Long, String> names = new HashMap<>();
        for (Tithe t : thisYear) {
            if (t.getMember() == null) continue;
            perMember.merge(t.getMember().getId(), t.getAmount(), BigDecimal::add);
            names.put(t.getMember().getId(), t.getMember().getFullName());
        }
        List<Map<String, Object>> top = perMember.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed()).limit(5)
                .map(e -> Map.<String, Object>of("memberId", e.getKey(), "name", names.get(e.getKey()), "total", e.getValue()))
                .toList();

        Set<Long> paidThisMonth = thisMonth.stream().filter(t -> t.getMember() != null)
                .map(t -> t.getMember().getId()).collect(Collectors.toSet());
        List<Member> all_members = members.findByChurchIdOrderByFullNameAsc(churchId);
        List<Map<String, Object>> unpaid = all_members.stream()
                .filter(m -> !paidThisMonth.contains(m.getId()))
                .map(m -> Map.<String, Object>of("id", m.getId(), "fullName", m.getFullName(), "phone", m.getPhone()))
                .toList();

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("memberCount", all_members.size());
        r.put("weekTotal", sum(since(all, week)));
        r.put("monthTotal", sum(thisMonth));
        r.put("yearTotal", sum(thisYear));
        r.put("methodBreakdown", byMethod(thisYear));
        r.put("monthlyTrend", monthlyTrend(all));
        r.put("topContributors", top);
        r.put("unpaidThisMonth", unpaid);
        return r;
    }

    // ---------------- manager ----------------
    @Transactional(readOnly = true)
    public Map<String, Object> manager() {
        List<Tithe> all = tithes.findAll();
        LocalDate today = LocalDate.now();
        LocalDateTime thisMonthStart = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime lastMonthStart = today.minusMonths(1).withDayOfMonth(1).atStartOfDay();

        BigDecimal thisMonth = sum(since(all, thisMonthStart));
        BigDecimal lastMonth = sum(all.stream()
                .filter(t -> !t.getPaymentDate().isBefore(lastMonthStart) && t.getPaymentDate().isBefore(thisMonthStart)).toList());
        BigDecimal growth = lastMonth.signum() == 0 ? null
                : thisMonth.subtract(lastMonth).multiply(BigDecimal.valueOf(100)).divide(lastMonth, 1, RoundingMode.HALF_UP);

        Map<Long, BigDecimal> perChurch = new HashMap<>();
        for (Tithe t : all)
            if (t.getChurch() != null) perChurch.merge(t.getChurch().getId(), t.getAmount(), BigDecimal::add);

        Map<Long, Long> memberCounts = members.findAll().stream()
                .collect(Collectors.groupingBy(m -> m.getChurch().getId(), Collectors.counting()));

        List<Church> churchList = churches.findAll();
        List<Map<String, Object>> ranking = churchList.stream()
                .map(c -> Map.<String, Object>of("churchId", c.getId(), "name", c.getName(),
                        "total", perChurch.getOrDefault(c.getId(), BigDecimal.ZERO),
                        "members", memberCounts.getOrDefault(c.getId(), 0L)))
                .sorted(Comparator.comparing((Map<String, Object> m) -> (BigDecimal) m.get("total")).reversed())
                .toList();

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("churchCount", churchList.size());
        r.put("memberCount", memberCounts.values().stream().mapToLong(Long::longValue).sum());
        r.put("totalAllTime", sum(all));
        r.put("monthTotal", thisMonth);
        r.put("lastMonthTotal", lastMonth);
        r.put("growthPercent", growth);
        r.put("methodDistribution", byMethod(all));
        r.put("monthlyTrend", monthlyTrend(all));
        r.put("churchRanking", ranking);
        return r;
    }
}
