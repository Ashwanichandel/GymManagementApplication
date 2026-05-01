package com.gym.service;

import com.gym.dto.PaymentDTO;
import com.gym.entity.Member;
import com.gym.entity.Payment;
import com.gym.exception.CustomException;
import com.gym.repository.MemberRepository;
import com.gym.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final MemberRepository memberRepository;
    private final NotificationService notificationService;

    @Transactional
    public PaymentDTO recordPayment(PaymentDTO dto) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new CustomException("Member not found", HttpStatus.NOT_FOUND));

        Payment payment = Payment.builder()
                .transactionId(generateTransactionId())
                .invoiceNumber(generateInvoiceNumber())
                .member(member)
                .amount(dto.getAmount())
                .paymentMethod(dto.getPaymentMethod())
                .status(Payment.PaymentStatus.COMPLETED)
                .paymentDate(dto.getPaymentDate() != null ? dto.getPaymentDate() : LocalDate.now())
                .planStartDate(dto.getPlanStartDate())
                .planEndDate(dto.getPlanEndDate())
                .membershipPlan(dto.getMembershipPlan() != null
                        ? dto.getMembershipPlan() : member.getMembershipPlan())
                .notes(dto.getNotes())
                .build();

        // Update member expiry date if plan dates provided
        if (dto.getPlanEndDate() != null) {
            member.setExpiryDate(dto.getPlanEndDate());
            member.setStatus(Member.MemberStatus.ACTIVE);
            memberRepository.save(member);
        }

        Payment saved = paymentRepository.save(payment);

        // Send payment confirmation email
        try {
            notificationService.sendPaymentConfirmation(member, saved);
        } catch (Exception e) {
            log.warn("Could not send payment confirmation email: {}", e.getMessage());
        }

        return toDTO(saved);
    }

    public PaymentDTO getPaymentById(Long id) {
        return toDTO(findPaymentById(id));
    }

    public List<PaymentDTO> getAllPayments() {
        return paymentRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<PaymentDTO> getPaymentsByMember(Long memberId) {
        return paymentRepository.findByMemberIdOrderByDateDesc(memberId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<PaymentDTO> getPaymentsBetween(LocalDate start, LocalDate end) {
        return paymentRepository.findPaymentsBetween(start, end)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<PaymentDTO> getRecentPayments(int limit) {
        return paymentRepository.findRecentPayments(PageRequest.of(0, limit))
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public PaymentDTO updatePaymentStatus(Long id, Payment.PaymentStatus status) {
        Payment payment = findPaymentById(id);
        payment.setStatus(status);
        return toDTO(paymentRepository.save(payment));
    }

    @Transactional
    public void deletePayment(Long id) {
        paymentRepository.delete(findPaymentById(id));
    }

    public BigDecimal getRevenueThisMonth() {
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end = LocalDate.now();
        return paymentRepository.sumAmountBetween(start, end);
    }

    public BigDecimal getRevenueThisYear() {
        return paymentRepository.sumAmountByYear(LocalDate.now().getYear());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Payment findPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new CustomException("Payment not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private String generateInvoiceNumber() {
        String year = String.valueOf(LocalDate.now().getYear());
        String month = String.format("%02d", LocalDate.now().getMonthValue());
        long count = paymentRepository.count() + 1;
        return "INV" + year + month + String.format("%05d", count);
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    public PaymentDTO toDTO(Payment p) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(p.getId());
        dto.setTransactionId(p.getTransactionId());
        dto.setInvoiceNumber(p.getInvoiceNumber());
        dto.setMemberId(p.getMember().getId());
        dto.setMemberName(p.getMember().getFirstName() + " " + p.getMember().getLastName());
        dto.setMemberCode(p.getMember().getMemberCode());
        dto.setAmount(p.getAmount());
        dto.setPaymentMethod(p.getPaymentMethod());
        dto.setStatus(p.getStatus());
        dto.setPaymentDate(p.getPaymentDate());
        dto.setPlanStartDate(p.getPlanStartDate());
        dto.setPlanEndDate(p.getPlanEndDate());
        dto.setMembershipPlan(p.getMembershipPlan());
        dto.setNotes(p.getNotes());
        dto.setCreatedAt(p.getCreatedAt());
        return dto;
    }
}