package com.gym.controller;

import com.gym.dto.BookingDTO;
import com.gym.entity.Booking;
import com.gym.entity.GymSlot;
import com.gym.entity.TrainerSlot;
import com.gym.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Manage slot bookings for members and trainer sessions")
public class BookingController {

    private final BookingService bookingService;

    // ── Bookings CRUD ─────────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Create a new booking")
    public ResponseEntity<BookingDTO> createBooking(@Valid @RequestBody BookingDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(dto));
    }

    @GetMapping
    @Operation(summary = "Get all bookings")
    public ResponseEntity<List<BookingDTO>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get booking by ID")
    public ResponseEntity<BookingDTO> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    @GetMapping("/member/{memberId}")
    @Operation(summary = "Get all bookings for a member")
    public ResponseEntity<List<BookingDTO>> getMemberBookings(@PathVariable Long memberId) {
        return ResponseEntity.ok(bookingService.getMemberBookings(memberId));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get bookings by status")
    public ResponseEntity<List<BookingDTO>> getByStatus(@PathVariable Booking.BookingStatus status) {
        return ResponseEntity.ok(bookingService.getBookingsByStatus(status));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a booking")
    public ResponseEntity<BookingDTO> cancelBooking(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = (body != null) ? body.getOrDefault("reason", "Cancelled by member") : "Cancelled";
        return ResponseEntity.ok(bookingService.cancelBooking(id, reason));
    }

    @PatchMapping("/{id}/attended")
    @Operation(summary = "Mark booking as attended")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF','TRAINER')")
    public ResponseEntity<BookingDTO> markAttended(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.markAttended(id));
    }

    @PatchMapping("/{id}/noshow")
    @Operation(summary = "Mark booking as no-show")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF','TRAINER')")
    public ResponseEntity<BookingDTO> markNoShow(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.markNoShow(id));
    }

    // ── Gym Slots ─────────────────────────────────────────────────────────────

    @PostMapping("/gym-slots")
    @Operation(summary = "Create a new gym slot")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<GymSlot> createGymSlot(@RequestBody GymSlot slot) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createGymSlot(slot));
    }

    @GetMapping("/gym-slots/available")
    @Operation(summary = "Get available gym slots for a date")
    public ResponseEntity<List<GymSlot>> getAvailableGymSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(bookingService.getAvailableGymSlots(date));
    }

    @GetMapping("/gym-slots")
    @Operation(summary = "Get all gym slots for a date")
    public ResponseEntity<List<GymSlot>> getGymSlotsByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(bookingService.getGymSlotsByDate(date));
    }

    // ── Trainer Slots ─────────────────────────────────────────────────────────

    @PostMapping("/trainer-slots")
    @Operation(summary = "Create a new trainer slot")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF','TRAINER')")
    public ResponseEntity<TrainerSlot> createTrainerSlot(@RequestBody TrainerSlot slot) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createTrainerSlot(slot));
    }

    @GetMapping("/trainer-slots/{trainerId}")
    @Operation(summary = "Get all slots for a trainer")
    public ResponseEntity<List<TrainerSlot>> getTrainerSlots(@PathVariable Long trainerId) {
        return ResponseEntity.ok(bookingService.getTrainerSlots(trainerId));
    }

    @GetMapping("/trainer-slots/{trainerId}/available")
    @Operation(summary = "Get available slots for a trainer")
    public ResponseEntity<List<TrainerSlot>> getAvailableTrainerSlots(@PathVariable Long trainerId) {
        return ResponseEntity.ok(bookingService.getAvailableTrainerSlots(trainerId));
    }
}