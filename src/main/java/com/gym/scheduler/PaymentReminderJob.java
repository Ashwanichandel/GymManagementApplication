package com.gym.scheduler;

import com.gym.entity.Member;
import com.gym.repository.MemberRepository;
import com.gym.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentReminderJob {

    private final MemberRepository memberRepository;
    private final NotificationService notificationService;

    /**
     * Runs every day at 9:00 AM.
     * Sends reminder emails to members whose membership expires in 7 days.
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void sendSevenDayReminders() {
        log.info("[Scheduler] Running 7-day expiry reminder job...");
        LocalDate targetDate = LocalDate.now().plusDays(7);
        List<Member> members = memberRepository
                .findMembersExpiringBetween(targetDate, targetDate);

        log.info("[Scheduler] Found {} members expiring in 7 days", members.size());
        notificationService.sendBulkExpiryReminders(members, 7);
    }

    /**
     * Runs every day at 9:30 AM.
     * Sends reminder emails to members whose membership expires in 3 days.
     */
    @Scheduled(cron = "0 30 9 * * *")
    public void sendThreeDayReminders() {
        log.info("[Scheduler] Running 3-day expiry reminder job...");
        LocalDate targetDate = LocalDate.now().plusDays(3);
        List<Member> members = memberRepository
                .findMembersExpiringBetween(targetDate, targetDate);

        log.info("[Scheduler] Found {} members expiring in 3 days", members.size());
        notificationService.sendBulkExpiryReminders(members, 3);
    }

    /**
     * Runs every day at 10:00 AM.
     * Sends reminder to members whose membership expires today.
     */
    @Scheduled(cron = "0 0 10 * * *")
    public void sendTodayExpiryReminders() {
        log.info("[Scheduler] Running today-expiry reminder job...");
        LocalDate today = LocalDate.now();
        List<Member> members = memberRepository
                .findMembersExpiringBetween(today, today);

        log.info("[Scheduler] Found {} members expiring today", members.size());
        notificationService.sendBulkExpiryReminders(members, 0);
    }
}