package com.gym.scheduler;

import com.gym.entity.Member;
import com.gym.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiryJob {

    private final MemberRepository memberRepository;

    /**
     * Runs every day at midnight.
     * Marks members whose expiry date has passed as EXPIRED.
     */
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void markExpiredMembers() {
        log.info("[Scheduler] Running membership expiry job...");

        List<Member> expiredMembers = memberRepository.findExpiredActiveMembers(LocalDate.now());

        int count = 0;
        for (Member member : expiredMembers) {
            member.setStatus(Member.MemberStatus.EXPIRED);
            memberRepository.save(member);
            count++;
        }

        log.info("[Scheduler] Marked {} members as EXPIRED", count);
    }

    /**
     * Runs every Sunday at 11:00 PM — weekly cleanup log.
     */
    @Scheduled(cron = "0 0 23 * * SUN")
    public void weeklyStatusReport() {
        long active  = memberRepository.countByStatus(Member.MemberStatus.ACTIVE);
        long expired = memberRepository.countByStatus(Member.MemberStatus.EXPIRED);
        long inactive = memberRepository.countByStatus(Member.MemberStatus.INACTIVE);
        long total   = memberRepository.count();

        log.info("[Weekly Report] Total={} | Active={} | Expired={} | Inactive={}",
                total, active, expired, inactive);
    }
}