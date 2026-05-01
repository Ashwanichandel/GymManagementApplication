package com.gym.repository;

import com.gym.entity.Trainer;
import com.gym.entity.TrainerSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer, Long> {

    Optional<Trainer> findByEmail(String email);

    List<Trainer> findByStatus(Trainer.TrainerStatus status);

    @Query("SELECT t FROM Trainer t WHERE LOWER(t.firstName) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(t.lastName) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(t.specialization) LIKE LOWER(CONCAT('%',:search,'%'))")
    List<Trainer> searchTrainers(@Param("search") String search);

    @Query("SELECT COUNT(t) FROM Trainer t WHERE t.status = :status")
    Long countByStatus(@Param("status") Trainer.TrainerStatus status);
}