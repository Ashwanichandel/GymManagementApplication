package com.gym.repository;

import com.gym.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByMemberId(Long memberId);

    List<Booking> findByStatus(Booking.BookingStatus status);

    @Query("SELECT b FROM Booking b WHERE b.gymSlot.date = :date")
    List<Booking> findByGymSlotDate(@Param("date") LocalDate date);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.gymSlot.date = :date")
    Long countByDate(@Param("date") LocalDate date);

    @Query("SELECT b FROM Booking b WHERE b.member.id = :memberId AND b.status = :status")
    List<Booking> findByMemberIdAndStatus(@Param("memberId") Long memberId,
                                          @Param("status") Booking.BookingStatus status);

    @Query("SELECT b FROM Booking b WHERE b.trainerSlot.trainer.id = :trainerId")
    List<Booking> findByTrainerId(@Param("trainerId") Long trainerId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'CONFIRMED'")
    Long countConfirmed();

    @Query("SELECT b FROM Booking b WHERE b.member.id = :memberId " +
            "AND b.gymSlot.date = :date AND b.gymSlot.id = :slotId")
    List<Booking> findExistingGymBooking(@Param("memberId") Long memberId,
                                         @Param("date") LocalDate date,
                                         @Param("slotId") Long slotId);
}