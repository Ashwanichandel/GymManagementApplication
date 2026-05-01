package com.gym.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "gym_slots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GymSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "max_capacity")
    private Integer maxCapacity;

    @Column(name = "current_bookings")
    private Integer currentBookings = 0;

    @Enumerated(EnumType.STRING)
    private SlotType slotType;

    @Column(name = "is_available")
    private boolean available = true;

    public enum SlotType {
        GENERAL, YOGA, ZUMBA, SPINNING, CROSSFIT, PILATES
    }
}