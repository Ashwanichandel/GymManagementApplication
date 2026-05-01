package com.gym.service;

import com.gym.dto.DashboardDTO;
import com.gym.entity.Member;
import com.gym.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final MemberRepository memberRepository;
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;
    private final BookingRepository bookingRepository;
    private final TrainerRepository trainerRepository;

    public DashboardDTO getDashboard() {
        LocalDate today = LocalDate.now();
        LocalDate monthStart = today.withDayOfMonth(1);
        int currentYear = today.getYear();

        // ── Member stats ──────────────────────────────────────────────────────
        long totalMembers   = memberRepository.count();
        long activeMembers  = memberRepository.countByStatus(Member.MemberStatus.ACTIVE);
        long expiredMembers = memberRepository.countByStatus(Member.MemberStatus.EXPIRED);
        long newThisMonth   = memberRepository.countNewMembersBetween(monthStart, today);

        // ── Revenue stats ─────────────────────────────────────────────────────
        BigDecimal revenueMonth = paymentRepository.sumAmountBetween(monthStart, today);
        BigDecimal revenueYear  = paymentRepository.sumAmountByYear(currentYear);
        BigDecimal pending      = paymentRepository.sumPendingPayments();

        // ── Attendance ────────────────────────────────────────────────────────
        long todayAttendance   = attendanceRepository.countByDate(today);
        long monthlyAttendance = attendanceRepository.countBetween(monthStart, today);

        // ── Trainers ──────────────────────────────────────────────────────────
        long totalTrainers  = trainerRepository.count();
        long activeTrainers = trainerRepository.countByStatus(com.gym.entity.Trainer.TrainerStatus.ACTIVE);

        // ── Bookings ──────────────────────────────────────────────────────────
        long todayBookings   = bookingRepository.countByDate(today);
        long pendingBookings = bookingRepository.countConfirmed();

        // ── Monthly revenue chart ─────────────────────────────────────────────
        List<Object[]> rawRevenue = paymentRepository.monthlyRevenue(currentYear);
        List<DashboardDTO.MonthlyRevenue> monthlyRevenue = buildMonthlyRevenue(rawRevenue);

        // ── Monthly attendance chart ──────────────────────────────────────────
        List<Object[]> rawAttendance = attendanceRepository.monthlyAttendance(currentYear);
        List<DashboardDTO.MonthlyAttendance> monthlyAtt = buildMonthlyAttendance(rawAttendance);

        // ── Members by plan ───────────────────────────────────────────────────
        List<Object[]> rawByPlan = memberRepository.countMembersByPlan();
        Map<String, Long> membersByPlan = new LinkedHashMap<>();
        for (Object[] row : rawByPlan) {
            membersByPlan.put(row[0].toString(), (Long) row[1]);
        }

        // ── Members by status ─────────────────────────────────────────────────
        List<Object[]> rawByStatus = memberRepository.countMembersByStatus();
        Map<String, Long> membersByStatus = new LinkedHashMap<>();
        for (Object[] row : rawByStatus) {
            membersByStatus.put(row[0].toString(), (Long) row[1]);
        }

        // ── Recent members ────────────────────────────────────────────────────
        List<DashboardDTO.RecentMember> recentMembers = memberRepository
                .findAll(PageRequest.of(0, 5, org.springframework.data.domain.Sort.by("createdAt").descending()))
                .stream()
                .map(m -> DashboardDTO.RecentMember.builder()
                        .id(m.getId())
                        .name(m.getFirstName() + " " + m.getLastName())
                        .memberCode(m.getMemberCode())
                        .plan(m.getMembershipPlan() != null ? m.getMembershipPlan().name() : "")
                        .joinDate(m.getJoinDate() != null ? m.getJoinDate().toString() : "")
                        .status(m.getStatus() != null ? m.getStatus().name() : "")
                        .build())
                .collect(Collectors.toList());

        // ── Recent payments ───────────────────────────────────────────────────
        List<DashboardDTO.RecentPayment> recentPayments = paymentRepository
                .findRecentPayments(PageRequest.of(0, 5))
                .stream()
                .map(p -> DashboardDTO.RecentPayment.builder()
                        .id(p.getId())
                        .memberName(p.getMember().getFirstName() + " " + p.getMember().getLastName())
                        .amount("₹" + p.getAmount())
                        .method(p.getPaymentMethod() != null ? p.getPaymentMethod().name() : "")
                        .date(p.getPaymentDate() != null ? p.getPaymentDate().toString() : "")
                        .status(p.getStatus() != null ? p.getStatus().name() : "")
                        .build())
                .collect(Collectors.toList());

        // ── Expiring memberships (next 7 days) ────────────────────────────────
        List<DashboardDTO.ExpiringMembership> expiring = memberRepository
                .findMembersExpiringBetween(today, today.plusDays(7))
                .stream()
                .map(m -> DashboardDTO.ExpiringMembership.builder()
                        .memberId(m.getId())
                        .memberName(m.getFirstName() + " " + m.getLastName())
                        .memberCode(m.getMemberCode())
                        .expiryDate(m.getExpiryDate() != null ? m.getExpiryDate().toString() : "")
                        .daysLeft(m.getExpiryDate() != null
                                ? (int) (m.getExpiryDate().toEpochDay() - today.toEpochDay()) : 0)
                        .build())
                .collect(Collectors.toList());

        return DashboardDTO.builder()
                .totalMembers(totalMembers)
                .activeMembers(activeMembers)
                .expiredMembers(expiredMembers)
                .newMembersThisMonth(newThisMonth)
                .totalRevenueThisMonth(revenueMonth)
                .totalRevenueThisYear(revenueYear)
                .pendingPayments(pending)
                .todayAttendance(todayAttendance)
                .totalAttendanceThisMonth(monthlyAttendance)
                .totalTrainers(totalTrainers)
                .activeTrainers(activeTrainers)
                .todayBookings(todayBookings)
                .pendingBookings(pendingBookings)
                .monthlyRevenue(monthlyRevenue)
                .monthlyAttendance(monthlyAtt)
                .membersByPlan(membersByPlan)
                .membersByStatus(membersByStatus)
                .recentMembers(recentMembers)
                .recentPayments(recentPayments)
                .expiringMemberships(expiring)
                .build();
    }

    // ── Chart helpers ─────────────────────────────────────────────────────────

    private List<DashboardDTO.MonthlyRevenue> buildMonthlyRevenue(List<Object[]> raw) {
        Map<Integer, BigDecimal> map = new LinkedHashMap<>();
        for (Object[] row : raw) {
            map.put(((Number) row[0]).intValue(), (BigDecimal) row[1]);
        }
        List<DashboardDTO.MonthlyRevenue> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            result.add(DashboardDTO.MonthlyRevenue.builder()
                    .month(Month.of(i).getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                    .amount(map.getOrDefault(i, BigDecimal.ZERO))
                    .build());
        }
        return result;
    }

    private List<DashboardDTO.MonthlyAttendance> buildMonthlyAttendance(List<Object[]> raw) {
        Map<Integer, Long> map = new LinkedHashMap<>();
        for (Object[] row : raw) {
            map.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue());
        }
        List<DashboardDTO.MonthlyAttendance> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            result.add(DashboardDTO.MonthlyAttendance.builder()
                    .month(Month.of(i).getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                    .count(map.getOrDefault(i, 0L))
                    .build());
        }
        return result;
    }
}