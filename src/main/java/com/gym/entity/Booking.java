package com.gym.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_type")
    private BookingType bookingType;

    @ManyToOne
    @JoinColumn(name = "trainer_slot_id")
    private TrainerSlot trainerSlot;

    @ManyToOne
    @JoinColumn(name = "gym_slot_id")
    private GymSlot gymSlot;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private String notes;

    @Column(name = "booked_at")
    private LocalDateTime bookedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @PrePersist
    protected void onCreate() {
        bookedAt = LocalDateTime.now();
    }

    public enum BookingType {
        TRAINER_SESSION, GYM_SLOT, CLASS
    }

    public enum BookingStatus {
        CONFIRMED, CANCELLED, ATTENDED, NO_SHOW
    }
}