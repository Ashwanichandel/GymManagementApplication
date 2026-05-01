package com.gym.repository;

import com.gym.entity.GymSlot;
import com.gym.entity.TrainerSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SlotRepository extends JpaRepository<GymSlot, Long> {

    @Query("SELECT gs FROM GymSlot gs WHERE gs.date = :date AND gs.available = true")
    List<GymSlot> findAvailableByDate(@Param("date") LocalDate date);

    @Query("SELECT gs FROM GymSlot gs WHERE gs.date BETWEEN :start AND :end")
    List<GymSlot> findByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT gs FROM GymSlot gs WHERE gs.date = :date")
    List<GymSlot> findByDate(@Param("date") LocalDate date);

    List<GymSlot> findBySlotType(GymSlot.SlotType slotType);
}

// TrainerSlotRepository (inner interface - created as separate file below)