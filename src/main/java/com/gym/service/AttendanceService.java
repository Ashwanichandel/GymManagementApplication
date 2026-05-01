package com.gym.service;

import com.gym.entity.Attendance;
import com.gym.entity.Member;
import com.gym.exception.CustomException;
import com.gym.repository.AttendanceRepository;
import com.gym.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final MemberRepository memberRepository;

    /**
     * QR scan – check in or check out automatically.
     */
    @Transactional
    public Attendance scanQR(String memberCode) {
        Member member = memberRepository.findByMemberCode(memberCode)
                .orElseThrow(() -> new CustomException("Invalid QR – member not found", HttpStatus.NOT_FOUND));

        validateActiveMember(member);

        Optional<Attendance> existing = attendanceRepository
                .findByMemberIdAndDate(member.getId(), LocalDate.now());

        if (existing.isPresent()) {
            Attendance att = existing.get();
            if (att.getCheckOutTime() == null) {
                // Check-out
                att.setCheckOutTime(LocalTime.now());
                att.setDurationMinutes((int) ChronoUnit.MINUTES.between(att.getCheckInTime(), att.getCheckOutTime()));
                return attendanceRepository.save(att);
            } else {
                throw new CustomException("Member already checked in and out today", HttpStatus.CONFLICT);
            }
        }

        // Check-in
        Attendance attendance = Attendance.builder()
                .member(member)
                .checkInDate(LocalDate.now())
                .checkInTime(LocalTime.now())
                .entryMode(Attendance.EntryMode.QR_SCAN)
                .build();
        return attendanceRepository.save(attendance);
    }

    /**
     * Manual check-in by staff.
     */
    @Transactional
    public Attendance manualCheckIn(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException("Member not found", HttpStatus.NOT_FOUND));
        validateActiveMember(member);

        Optional<Attendance> existing = attendanceRepository
                .findByMemberIdAndDate(memberId, LocalDate.now());
        if (existing.isPresent()) {
            throw new CustomException("Member already checked in today", HttpStatus.CONFLICT);
        }

        Attendance attendance = Attendance.builder()
                .member(member)
                .checkInDate(LocalDate.now())
                .checkInTime(LocalTime.now())
                .entryMode(Attendance.EntryMode.MANUAL)
                .build();
        return attendanceRepository.save(attendance);
    }

    /**
     * Manual check-out.
     */
    @Transactional
    public Attendance manualCheckOut(Long memberId) {
        Attendance att = attendanceRepository
                .findByMemberIdAndDate(memberId, LocalDate.now())
                .orElseThrow(() -> new CustomException("No check-in found for today", HttpStatus.NOT_FOUND));

        if (att.getCheckOutTime() != null) {
            throw new CustomException("Member already checked out", HttpStatus.CONFLICT);
        }

        att.setCheckOutTime(LocalTime.now());
        att.setDurationMinutes((int) ChronoUnit.MINUTES.between(att.getCheckInTime(), att.getCheckOutTime()));
        return attendanceRepository.save(att);
    }

    public List<Attendance> getMemberAttendance(Long memberId) {
        return attendanceRepository.findByMemberIdOrderByDateDesc(memberId);
    }

    public List<Attendance> getTodayAttendance() {
        return attendanceRepository.findByCheckInDate(LocalDate.now());
    }

    public List<Attendance> getAttendanceBetween(LocalDate start, LocalDate end) {
        return attendanceRepository.findBetween(start, end);
    }

    public Long getTodayCount() {
        return attendanceRepository.countByDate(LocalDate.now());
    }

    public Long getMonthlyCount() {
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        return attendanceRepository.countBetween(start, LocalDate.now());
    }

    public List<Object[]> getMonthlyAttendanceStats(int year) {
        return attendanceRepository.monthlyAttendance(year);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void validateActiveMember(Member member) {
        if (member.getStatus() != Member.MemberStatus.ACTIVE) {
            throw new CustomException("Member is not active. Status: " + member.getStatus(),
                    HttpStatus.FORBIDDEN, "MEMBER_NOT_ACTIVE");
        }
        if (member.getExpiryDate() != null && member.getExpiryDate().isBefore(LocalDate.now())) {
            throw new CustomException("Member membership has expired", HttpStatus.FORBIDDEN, "MEMBERSHIP_EXPIRED");
        }
    }
}