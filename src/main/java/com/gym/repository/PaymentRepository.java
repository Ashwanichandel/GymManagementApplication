package com.gym.repository;

import com.gym.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByMemberId(Long memberId);
    Optional<Payment> findByTransactionId(String transactionId);
    Optional<Payment> findByInvoiceNumber(String invoiceNumber);

    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :start AND :end")
    List<Payment> findPaymentsBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT p FROM Payment p WHERE p.member.id = :memberId ORDER BY p.paymentDate DESC")
    List<Payment> findByMemberIdOrderByDateDesc(@Param("memberId") Long memberId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'COMPLETED' " +
            "AND p.paymentDate BETWEEN :start AND :end")
    BigDecimal sumAmountBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'COMPLETED' " +
            "AND YEAR(p.paymentDate) = :year")
    BigDecimal sumAmountByYear(@Param("year") int year);

    @Query("SELECT MONTH(p.paymentDate), COALESCE(SUM(p.amount), 0) FROM Payment p " +
            "WHERE p.status = 'COMPLETED' AND YEAR(p.paymentDate) = :year " +
            "GROUP BY MONTH(p.paymentDate) ORDER BY MONTH(p.paymentDate)")
    List<Object[]> monthlyRevenue(@Param("year") int year);

    @Query("SELECT p FROM Payment p ORDER BY p.createdAt DESC")
    List<Payment> findRecentPayments(org.springframework.data.domain.Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'PENDING'")
    BigDecimal sumPendingPayments();
}