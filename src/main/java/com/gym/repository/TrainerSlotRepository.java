package com.gym.repository;

import com.gym.entity.TrainerSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrainerSlotRepository extends JpaRepository<TrainerSlot, Long> {

    List<TrainerSlot> findByTrainerId(Long trainerId);

    @Query("SELECT ts FROM TrainerSlot ts WHERE ts.trainer.id = :trainerId AND ts.available = true")
    List<TrainerSlot> findAvailableByTrainerId(@Param("trainerId") Long trainerId);

    @Query("SELECT ts FROM TrainerSlot ts WHERE ts.available = true AND ts.currentBookings < ts.maxCapacity")
    List<TrainerSlot> findAllAvailable();

    List<TrainerSlot> findByDayOfWeek(TrainerSlot.DayOfWeek dayOfWeek);
}