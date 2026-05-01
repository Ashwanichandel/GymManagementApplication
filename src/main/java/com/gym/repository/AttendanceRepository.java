package com.gym.repository;

import com.gym.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByMemberId(Long memberId);

    List<Attendance> findByCheckInDate(LocalDate date);

    @Query("SELECT a FROM Attendance a WHERE a.member.id = :memberId AND a.checkInDate = :date")
    Optional<Attendance> findByMemberIdAndDate(@Param("memberId") Long memberId, @Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.checkInDate = :date")
    Long countByDate(@Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.member.id = :memberId " +
            "AND a.checkInDate BETWEEN :start AND :end")
    Long countByMemberAndDateRange(@Param("memberId") Long memberId,
                                   @Param("start") LocalDate start,
                                   @Param("end") LocalDate end);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.checkInDate BETWEEN :start AND :end")
    Long countBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT MONTH(a.checkInDate), COUNT(a) FROM Attendance a " +
            "WHERE YEAR(a.checkInDate) = :year " +
            "GROUP BY MONTH(a.checkInDate) ORDER BY MONTH(a.checkInDate)")
    List<Object[]> monthlyAttendance(@Param("year") int year);

    @Query("SELECT a FROM Attendance a WHERE a.checkInDate BETWEEN :start AND :end ORDER BY a.checkInDate DESC")
    List<Attendance> findBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT a FROM Attendance a WHERE a.member.id = :memberId ORDER BY a.checkInDate DESC, a.checkInTime DESC")
    List<Attendance> findByMemberIdOrderByDateDesc(@Param("memberId") Long memberId);
}