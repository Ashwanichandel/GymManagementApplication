package com.gym.service;

import com.gym.entity.Attendance;
import com.gym.entity.Member;
import com.gym.entity.Payment;
import com.gym.repository.AttendanceRepository;
import com.gym.repository.MemberRepository;
import com.gym.repository.PaymentRepository;
import com.gym.util.ExcelUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final MemberRepository memberRepository;
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;
    private final ExcelUtil excelUtil;

    public byte[] exportAllMembers() throws IOException {
        List<Member> members = memberRepository.findAll();
        return excelUtil.exportMembers(members);
    }

    public byte[] exportMembersByStatus(Member.MemberStatus status) throws IOException {
        List<Member> members = memberRepository.findByStatus(status);
        return excelUtil.exportMembers(members);
    }

    public byte[] exportPayments(LocalDate start, LocalDate end) throws IOException {
        List<Payment> payments = (start != null && end != null)
                ? paymentRepository.findPaymentsBetween(start, end)
                : paymentRepository.findAll();
        return excelUtil.exportPayments(payments);
    }

    public byte[] exportAttendance(LocalDate start, LocalDate end) throws IOException {
        List<Attendance> attendances = (start != null && end != null)
                ? attendanceRepository.findBetween(start, end)
                : attendanceRepository.findAll();
        return excelUtil.exportAttendance(attendances);
    }

    public byte[] exportMemberAttendance(Long memberId) throws IOException {
        List<Attendance> attendances = attendanceRepository.findByMemberIdOrderByDateDesc(memberId);
        return excelUtil.exportAttendance(attendances);
    }

    public byte[] exportMemberPayments(Long memberId) throws IOException {
        List<Payment> payments = paymentRepository.findByMemberIdOrderByDateDesc(memberId);
        return excelUtil.exportPayments(payments);
    }
}