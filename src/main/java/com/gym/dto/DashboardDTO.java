package com.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {

    // Overview stats
    private Long totalMembers;
    private Long activeMembers;
    private Long expiredMembers;
    private Long newMembersThisMonth;

    private BigDecimal totalRevenueThisMonth;
    private BigDecimal totalRevenueThisYear;
    private BigDecimal pendingPayments;

    private Long todayAttendance;
    private Long totalAttendanceThisMonth;

    private Long totalTrainers;
    private Long activeTrainers;

    private Long todayBookings;
    private Long pendingBookings;

    // Charts data
    private List<MonthlyRevenue> monthlyRevenue;
    private List<MonthlyAttendance> monthlyAttendance;
    private Map<String, Long> membersByPlan;
    private Map<String, Long> membersByStatus;

    // Recent activity
    private List<RecentMember> recentMembers;
    private List<RecentPayment> recentPayments;

    // Expiring soon
    private List<ExpiringMembership> expiringMemberships;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MonthlyRevenue {
        private String month;
        private BigDecimal amount;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MonthlyAttendance {
        private String month;
        private Long count;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RecentMember {
        private Long id;
        private String name;
        private String memberCode;
        private String plan;
        private String joinDate;
        private String status;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RecentPayment {
        private Long id;
        private String memberName;
        private String amount;
        private String method;
        private String date;
        private String status;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ExpiringMembership {
        private Long memberId;
        private String memberName;
        private String memberCode;
        private String expiryDate;
        private Integer daysLeft;
    }
}