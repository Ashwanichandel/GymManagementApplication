package com.gym.dto;

import com.gym.entity.Member;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MemberDTO {

    private Long id;
    private String memberCode;

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
    private String phone;

    private LocalDate dateOfBirth;
    private Member.Gender gender;
    private String address;
    private String profilePhoto;
    private String emergencyContactName;
    private String emergencyContactPhone;

    @NotNull(message = "Membership plan is required")
    private Member.MembershipPlan membershipPlan;

    private LocalDate joinDate;
    private LocalDate expiryDate;
    private Member.MemberStatus status;
    private String qrCode;
    private Long assignedTrainerId;
    private String assignedTrainerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Summary stats
    private Integer totalAttendance;
    private Double totalPaidAmount;
}