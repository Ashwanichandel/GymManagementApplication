package com.gym.service;

import com.gym.dto.BookingDTO;
import com.gym.entity.*;
import com.gym.exception.CustomException;
import com.gym.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final MemberRepository memberRepository;
    private final SlotRepository gymSlotRepository;
    private final TrainerSlotRepository trainerSlotRepository;
    private final NotificationService notificationService;

    @Transactional
    public BookingDTO createBooking(BookingDTO dto) {
        Member member = memberRepository.findById(dto.getMemberId())
                .orElseThrow(() -> new CustomException("Member not found", HttpStatus.NOT_FOUND));

        if (member.getStatus() != Member.MemberStatus.ACTIVE) {
            throw new CustomException("Only active members can book slots", HttpStatus.FORBIDDEN);
        }

        Booking booking = Booking.builder()
                .member(member)
                .bookingType(dto.getBookingType())
                .status(Booking.BookingStatus.CONFIRMED)
                .notes(dto.getNotes())
                .build();

        if (dto.getBookingType() == Booking.BookingType.GYM_SLOT) {
            bookGymSlot(booking, dto.getGymSlotId(), member.getId());
        } else if (dto.getBookingType() == Booking.BookingType.TRAINER_SESSION) {
            bookTrainerSlot(booking, dto.getTrainerSlotId());
        }

        Booking saved = bookingRepository.save(booking);

        try {
            notificationService.sendBookingConfirmation(member, saved);
        } catch (Exception ignored) {}

        return toDTO(saved);
    }

    @Transactional
    public BookingDTO cancelBooking(Long bookingId, String reason) {
        Booking booking = findById(bookingId);

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new CustomException("Booking is already cancelled", HttpStatus.CONFLICT);
        }

        // Release slot capacity
        if (booking.getGymSlot() != null) {
            GymSlot slot = booking.getGymSlot();
            slot.setCurrentBookings(Math.max(0, slot.getCurrentBookings() - 1));
            gymSlotRepository.save(slot);
        }
        if (booking.getTrainerSlot() != null) {
            TrainerSlot slot = booking.getTrainerSlot();
            slot.setCurrentBookings(Math.max(0, slot.getCurrentBookings() - 1));
            trainerSlotRepository.save(slot);
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancellationReason(reason);

        return toDTO(bookingRepository.save(booking));
    }

    public BookingDTO getBookingById(Long id) {
        return toDTO(findById(id));
    }

    public List<BookingDTO> getAllBookings() {
        return bookingRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<BookingDTO> getMemberBookings(Long memberId) {
        return bookingRepository.findByMemberId(memberId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<BookingDTO> getBookingsByStatus(Booking.BookingStatus status) {
        return bookingRepository.findByStatus(status)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public BookingDTO markAttended(Long bookingId) {
        Booking booking = findById(bookingId);
        booking.setStatus(Booking.BookingStatus.ATTENDED);
        return toDTO(bookingRepository.save(booking));
    }

    @Transactional
    public BookingDTO markNoShow(Long bookingId) {
        Booking booking = findById(bookingId);
        booking.setStatus(Booking.BookingStatus.NO_SHOW);
        return toDTO(bookingRepository.save(booking));
    }

    // ── Gym slot management ───────────────────────────────────────────────────

    public GymSlot createGymSlot(GymSlot slot) {
        return gymSlotRepository.save(slot);
    }

    public List<GymSlot> getAvailableGymSlots(java.time.LocalDate date) {
        return gymSlotRepository.findAvailableByDate(date);
    }

    public List<GymSlot> getGymSlotsByDate(java.time.LocalDate date) {
        return gymSlotRepository.findByDate(date);
    }

    // ── Trainer slot management ───────────────────────────────────────────────

    public TrainerSlot createTrainerSlot(TrainerSlot slot) {
        return trainerSlotRepository.save(slot);
    }

    public List<TrainerSlot> getTrainerSlots(Long trainerId) {
        return trainerSlotRepository.findByTrainerId(trainerId);
    }

    public List<TrainerSlot> getAvailableTrainerSlots(Long trainerId) {
        return trainerSlotRepository.findAvailableByTrainerId(trainerId);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void bookGymSlot(Booking booking, Long gymSlotId, Long memberId) {
        GymSlot slot = gymSlotRepository.findById(gymSlotId)
                .orElseThrow(() -> new CustomException("Gym slot not found", HttpStatus.NOT_FOUND));

        if (!slot.isAvailable()) {
            throw new CustomException("Slot is not available", HttpStatus.CONFLICT);
        }
        if (slot.getCurrentBookings() >= slot.getMaxCapacity()) {
            throw new CustomException("Slot is fully booked", HttpStatus.CONFLICT);
        }

        List<Booking> existing = bookingRepository.findExistingGymBooking(memberId, slot.getDate(), gymSlotId);
        if (!existing.isEmpty()) {
            throw new CustomException("Member already has a booking for this slot", HttpStatus.CONFLICT);
        }

        slot.setCurrentBookings(slot.getCurrentBookings() + 1);
        if (slot.getCurrentBookings() >= slot.getMaxCapacity()) {
            slot.setAvailable(false);
        }
        gymSlotRepository.save(slot);
        booking.setGymSlot(slot);
    }

    private void bookTrainerSlot(Booking booking, Long trainerSlotId) {
        TrainerSlot slot = trainerSlotRepository.findById(trainerSlotId)
                .orElseThrow(() -> new CustomException("Trainer slot not found", HttpStatus.NOT_FOUND));

        if (!slot.isAvailable()) {
            throw new CustomException("Trainer slot is not available", HttpStatus.CONFLICT);
        }
        if (slot.getCurrentBookings() >= slot.getMaxCapacity()) {
            throw new CustomException("Trainer slot is fully booked", HttpStatus.CONFLICT);
        }

        slot.setCurrentBookings(slot.getCurrentBookings() + 1);
        if (slot.getCurrentBookings() >= slot.getMaxCapacity()) {
            slot.setAvailable(false);
        }
        trainerSlotRepository.save(slot);
        booking.setTrainerSlot(slot);
    }

    private Booking findById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new CustomException("Booking not found with id: " + id, HttpStatus.NOT_FOUND));
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private BookingDTO toDTO(Booking b) {
        BookingDTO dto = new BookingDTO();
        dto.setId(b.getId());
        dto.setMemberId(b.getMember().getId());
        dto.setMemberName(b.getMember().getFirstName() + " " + b.getMember().getLastName());
        dto.setBookingType(b.getBookingType());
        dto.setStatus(b.getStatus());
        dto.setNotes(b.getNotes());
        dto.setBookedAt(b.getBookedAt());
        dto.setCancelledAt(b.getCancelledAt());
        dto.setCancellationReason(b.getCancellationReason());

        if (b.getGymSlot() != null) {
            GymSlot gs = b.getGymSlot();
            dto.setGymSlotId(gs.getId());
            dto.setSlotName(gs.getName());
            dto.setSlotDate(gs.getDate());
            dto.setSlotStartTime(gs.getStartTime());
            dto.setSlotEndTime(gs.getEndTime());
        }
        if (b.getTrainerSlot() != null) {
            TrainerSlot ts = b.getTrainerSlot();
            dto.setTrainerSlotId(ts.getId());
            dto.setTrainerName(ts.getTrainer().getFirstName() + " " + ts.getTrainer().getLastName());
            dto.setSlotStartTime(ts.getStartTime());
            dto.setSlotEndTime(ts.getEndTime());
        }
        return dto;
    }
}