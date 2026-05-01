package com.gym.repository;

import com.gym.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByMemberCode(String memberCode);
    Optional<Member> findByEmail(String email);

    List<Member> findByStatus(Member.MemberStatus status);
    List<Member> findByMembershipPlan(Member.MembershipPlan plan);
    List<Member> findByAssignedTrainerId(Long trainerId);

    @Query("SELECT m FROM Member m WHERE m.expiryDate BETWEEN :start AND :end")
    List<Member> findMembersExpiringBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT m FROM Member m WHERE m.expiryDate < :today AND m.status = 'ACTIVE'")
    List<Member> findExpiredActiveMembers(@Param("today") LocalDate today);

    @Query("SELECT COUNT(m) FROM Member m WHERE m.status = :status")
    Long countByStatus(@Param("status") Member.MemberStatus status);

    @Query("SELECT COUNT(m) FROM Member m WHERE m.joinDate >= :startDate AND m.joinDate <= :endDate")
    Long countNewMembersBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT m FROM Member m WHERE LOWER(m.firstName) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(m.lastName) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR LOWER(m.email) LIKE LOWER(CONCAT('%',:search,'%')) " +
            "OR m.memberCode LIKE CONCAT('%',:search,'%') " +
            "OR m.phone LIKE CONCAT('%',:search,'%')")
    List<Member> searchMembers(@Param("search") String search);

    @Query("SELECT m.membershipPlan, COUNT(m) FROM Member m WHERE m.status = 'ACTIVE' GROUP BY m.membershipPlan")
    List<Object[]> countMembersByPlan();

    @Query("SELECT m.status, COUNT(m) FROM Member m GROUP BY m.status")
    List<Object[]> countMembersByStatus();
}