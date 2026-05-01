package com.gym.dto;

import com.gym.entity.Member;
import com.gym.entity.Payment;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDTO {

    private Long id;
    private String transactionId;
    private String invoiceNumber;

    @NotNull(message = "Member ID is required")
    private Long memberId;
    private String memberName;
    private String memberCode;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotNull(message = "Payment method is required")
    private Payment.PaymentMethod paymentMethod;

    private Payment.PaymentStatus status;
    private LocalDate paymentDate;
    private LocalDate planStartDate;
    private LocalDate planEndDate;
    private Member.MembershipPlan membershipPlan;
    private String notes;
    private LocalDateTime createdAt;
}