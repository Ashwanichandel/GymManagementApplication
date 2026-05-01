package com.gym.service;

import com.google.zxing.WriterException;
import com.gym.dto.MemberDTO;
import com.gym.entity.Member;
import com.gym.entity.Trainer;
import com.gym.exception.CustomException;
import com.gym.repository.AttendanceRepository;
import com.gym.repository.MemberRepository;
import com.gym.repository.PaymentRepository;
import com.gym.repository.TrainerRepository;
import com.gym.util.QRCodeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberService {

    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final AttendanceRepository attendanceRepository;
    private final PaymentRepository paymentRepository;
    private final QRCodeUtil qrCodeUtil;

    // ── CRUD ──────────────────────────────────────────────────────────────────

    @Transactional
    public MemberDTO createMember(MemberDTO dto) {
        if (dto.getEmail() != null && memberRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new CustomException("Email already registered", HttpStatus.CONFLICT, "EMAIL_EXISTS");
        }

        Member member = toEntity(dto);
        member.setMemberCode(generateMemberCode());
        member.setJoinDate(dto.getJoinDate() != null ? dto.getJoinDate() : LocalDate.now());
        member.setExpiryDate(calculateExpiryDate(member.getJoinDate(), dto.getMembershipPlan()));
        member.setStatus(Member.MemberStatus.ACTIVE);

        // Generate QR Code
        try {
            String qrBase64 = qrCodeUtil.generateQRCode(member.getMemberCode());
            member.setQrCode(qrBase64);
        } catch (IOException | WriterException e) {
            log.warn("Could not generate QR code for member {}: {}", member.getMemberCode(), e.getMessage());
        }

        // Assign trainer if provided
        if (dto.getAssignedTrainerId() != null) {
            Trainer trainer = trainerRepository.findById(dto.getAssignedTrainerId())
                    .orElseThrow(() -> new CustomException("Trainer not found", HttpStatus.NOT_FOUND));
            member.setAssignedTrainer(trainer);
        }

        Member saved = memberRepository.save(member);
        return toDTO(saved);
    }

    public MemberDTO getMemberById(Long id) {
        Member member = findMemberById(id);
        MemberDTO dto = toDTO(member);
        enrichWithStats(dto, member);
        return dto;
    }

    public MemberDTO getMemberByCode(String code) {
        Member member = memberRepository.findByMemberCode(code)
                .orElseThrow(() -> new CustomException("Member not found with code: " + code, HttpStatus.NOT_FOUND));
        return toDTO(member);
    }

    public List<MemberDTO> getAllMembers() {
        return memberRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<MemberDTO> searchMembers(String query) {
        return memberRepository.searchMembers(query)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<MemberDTO> getMembersByStatus(Member.MemberStatus status) {
        return memberRepository.findByStatus(status)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public MemberDTO updateMember(Long id, MemberDTO dto) {
        Member member = findMemberById(id);

        // Email uniqueness check (excluding self)
        if (dto.getEmail() != null && !dto.getEmail().equals(member.getEmail())) {
            memberRepository.findByEmail(dto.getEmail()).ifPresent(m -> {
                if (!m.getId().equals(id))
                    throw new CustomException("Email already in use", HttpStatus.CONFLICT, "EMAIL_EXISTS");
            });
        }

        updateEntityFromDTO(member, dto);

        if (dto.getAssignedTrainerId() != null) {
            Trainer trainer = trainerRepository.findById(dto.getAssignedTrainerId())
                    .orElseThrow(() -> new CustomException("Trainer not found", HttpStatus.NOT_FOUND));
            member.setAssignedTrainer(trainer);
        } else if (dto.getAssignedTrainerId() == null && member.getAssignedTrainer() != null) {
            // Allow un-assigning trainer by sending null
            member.setAssignedTrainer(null);
        }

        return toDTO(memberRepository.save(member));
    }

    @Transactional
    public void deleteMember(Long id) {
        Member member = findMemberById(id);
        memberRepository.delete(member);
    }

    @Transactional
    public MemberDTO renewMembership(Long id, Member.MembershipPlan plan) {
        Member member = findMemberById(id);

        LocalDate startDate = member.getExpiryDate() != null && member.getExpiryDate().isAfter(LocalDate.now())
                ? member.getExpiryDate().plusDays(1)
                : LocalDate.now();

        member.setMembershipPlan(plan);
        member.setExpiryDate(calculateExpiryDate(startDate, plan));
        member.setStatus(Member.MemberStatus.ACTIVE);

        return toDTO(memberRepository.save(member));
    }

    @Transactional
    public MemberDTO updateStatus(Long id, Member.MemberStatus status) {
        Member member = findMemberById(id);
        member.setStatus(status);
        return toDTO(memberRepository.save(member));
    }

    public byte[] getMemberQRCode(String memberCode) {
        Member member = memberRepository.findByMemberCode(memberCode)
                .orElseThrow(() -> new CustomException("Member not found", HttpStatus.NOT_FOUND));
        try {
            return qrCodeUtil.generateQRCodeBytes(member.getMemberCode());
        } catch (IOException | WriterException e) {
            throw new CustomException("QR code generation failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new CustomException("Member not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    private String generateMemberCode() {
        String year = String.valueOf(LocalDate.now().getYear()).substring(2);
        String month = String.format("%02d", LocalDate.now().getMonthValue());
        long count = memberRepository.count() + 1;
        return "GYM" + year + month + String.format("%04d", count);
    }

    private LocalDate calculateExpiryDate(LocalDate startDate, Member.MembershipPlan plan) {
        if (plan == null) return startDate.plusMonths(1);
        return switch (plan) {
            case MONTHLY      -> startDate.plusMonths(1);
            case QUARTERLY    -> startDate.plusMonths(3);
            case HALF_YEARLY  -> startDate.plusMonths(6);
            case YEARLY       -> startDate.plusYears(1);
        };
    }

    private void enrichWithStats(MemberDTO dto, Member member) {
        LocalDate now = LocalDate.now();
        LocalDate monthStart = now.withDayOfMonth(1);

        Long attendance = attendanceRepository.countByMemberAndDateRange(
                member.getId(), monthStart, now);
        dto.setTotalAttendance(attendance != null ? attendance.intValue() : 0);
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    public MemberDTO toDTO(Member m) {
        MemberDTO dto = new MemberDTO();
        dto.setId(m.getId());
        dto.setMemberCode(m.getMemberCode());
        dto.setFirstName(m.getFirstName());
        dto.setLastName(m.getLastName());
        dto.setEmail(m.getEmail());
        dto.setPhone(m.getPhone());
        dto.setDateOfBirth(m.getDateOfBirth());
        dto.setGender(m.getGender());
        dto.setAddress(m.getAddress());
        dto.setProfilePhoto(m.getProfilePhoto());
        dto.setEmergencyContactName(m.getEmergencyContactName());
        dto.setEmergencyContactPhone(m.getEmergencyContactPhone());
        dto.setMembershipPlan(m.getMembershipPlan());
        dto.setJoinDate(m.getJoinDate());
        dto.setExpiryDate(m.getExpiryDate());
        dto.setStatus(m.getStatus());
        dto.setQrCode(m.getQrCode());
        dto.setCreatedAt(m.getCreatedAt());
        dto.setUpdatedAt(m.getUpdatedAt());

        if (m.getAssignedTrainer() != null) {
            dto.setAssignedTrainerId(m.getAssignedTrainer().getId());
            dto.setAssignedTrainerName(m.getAssignedTrainer().getFirstName()
                    + " " + m.getAssignedTrainer().getLastName());
        }
        return dto;
    }

    private Member toEntity(MemberDTO dto) {
        return Member.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .dateOfBirth(dto.getDateOfBirth())
                .gender(dto.getGender())
                .address(dto.getAddress())
                .profilePhoto(dto.getProfilePhoto())
                .emergencyContactName(dto.getEmergencyContactName())
                .emergencyContactPhone(dto.getEmergencyContactPhone())
                .membershipPlan(dto.getMembershipPlan())
                .build();
    }

    private void updateEntityFromDTO(Member m, MemberDTO dto) {
        if (dto.getFirstName() != null) m.setFirstName(dto.getFirstName());
        if (dto.getLastName() != null) m.setLastName(dto.getLastName());
        if (dto.getEmail() != null) m.setEmail(dto.getEmail());
        if (dto.getPhone() != null) m.setPhone(dto.getPhone());
        if (dto.getDateOfBirth() != null) m.setDateOfBirth(dto.getDateOfBirth());
        if (dto.getGender() != null) m.setGender(dto.getGender());
        if (dto.getAddress() != null) m.setAddress(dto.getAddress());
        if (dto.getProfilePhoto() != null) m.setProfilePhoto(dto.getProfilePhoto());
        if (dto.getEmergencyContactName() != null) m.setEmergencyContactName(dto.getEmergencyContactName());
        if (dto.getEmergencyContactPhone() != null) m.setEmergencyContactPhone(dto.getEmergencyContactPhone());
        if (dto.getMembershipPlan() != null) {
            m.setMembershipPlan(dto.getMembershipPlan());
        }
        if (dto.getStatus() != null) m.setStatus(dto.getStatus());
    }
}