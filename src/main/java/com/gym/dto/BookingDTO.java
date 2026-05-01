package com.gym.dto;

import com.gym.entity.Booking;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDTO {

    private Long id;

    @NotNull(message = "Member ID is required")
    private Long memberId;
    private String memberName;

    @NotNull(message = "Booking type is required")
    private Booking.BookingType bookingType;

    private Long trainerSlotId;
    private Long gymSlotId;

    private String trainerName;
    private String slotName;
    private LocalDate slotDate;
    private LocalTime slotStartTime;
    private LocalTime slotEndTime;

    private Booking.BookingStatus status;
    private String notes;
    private LocalDateTime bookedAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
}