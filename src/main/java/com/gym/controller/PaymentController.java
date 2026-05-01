package com.gym.controller;

import com.gym.dto.PaymentDTO;
import com.gym.entity.Payment;
import com.gym.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Manage member payments and invoices")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Record a new payment")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<PaymentDTO> recordPayment(@Valid @RequestBody PaymentDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.recordPayment(dto));
    }

    @GetMapping
    @Operation(summary = "Get all payments")
    public ResponseEntity<List<PaymentDTO>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment by ID")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @GetMapping("/member/{memberId}")
    @Operation(summary = "Get all payments for a member")
    public ResponseEntity<List<PaymentDTO>> getPaymentsByMember(@PathVariable Long memberId) {
        return ResponseEntity.ok(paymentService.getPaymentsByMember(memberId));
    }

    @GetMapping("/range")
    @Operation(summary = "Get payments between two dates")
    public ResponseEntity<List<PaymentDTO>> getPaymentsBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(paymentService.getPaymentsBetween(start, end));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get N most recent payments")
    public ResponseEntity<List<PaymentDTO>> getRecentPayments(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(paymentService.getRecentPayments(limit));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update payment status")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<PaymentDTO> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Payment.PaymentStatus status = Payment.PaymentStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(paymentService.updatePaymentStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a payment record")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return ResponseEntity.ok(Map.of("message", "Payment deleted successfully"));
    }

    @GetMapping("/revenue/month")
    @Operation(summary = "Get total revenue for the current month")
    public ResponseEntity<Map<String, BigDecimal>> getRevenueThisMonth() {
        return ResponseEntity.ok(Map.of("revenue", paymentService.getRevenueThisMonth()));
    }

    @GetMapping("/revenue/year")
    @Operation(summary = "Get total revenue for the current year")
    public ResponseEntity<Map<String, BigDecimal>> getRevenueThisYear() {
        return ResponseEntity.ok(Map.of("revenue", paymentService.getRevenueThisYear()));
    }
}