package com.gym.controller;

import com.gym.entity.Member;
import com.gym.service.ExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','STAFF')")
@Tag(name = "Export", description = "Export data to Excel (.xlsx)")
public class ExportController {

    private final ExportService exportService;

    // ── Members ───────────────────────────────────────────────────────────────

    @GetMapping("/members")
    @Operation(summary = "Export all members to Excel")
    public ResponseEntity<byte[]> exportAllMembers() throws IOException {
        byte[] data = exportService.exportAllMembers();
        return buildExcelResponse(data, "members_all.xlsx");
    }

    @GetMapping("/members/status/{status}")
    @Operation(summary = "Export members filtered by status to Excel")
    public ResponseEntity<byte[]> exportMembersByStatus(
            @PathVariable Member.MemberStatus status) throws IOException {
        byte[] data = exportService.exportMembersByStatus(status);
        return buildExcelResponse(data, "members_" + status.name().toLowerCase() + ".xlsx");
    }

    // ── Payments ──────────────────────────────────────────────────────────────

    @GetMapping("/payments")
    @Operation(summary = "Export payments to Excel (optional date range)")
    public ResponseEntity<byte[]> exportPayments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end)
            throws IOException {
        byte[] data = exportService.exportPayments(start, end);
        return buildExcelResponse(data, "payments.xlsx");
    }

    @GetMapping("/payments/member/{memberId}")
    @Operation(summary = "Export all payments for a specific member")
    public ResponseEntity<byte[]> exportMemberPayments(@PathVariable Long memberId) throws IOException {
        byte[] data = exportService.exportMemberPayments(memberId);
        return buildExcelResponse(data, "payments_member_" + memberId + ".xlsx");
    }

    // ── Attendance ────────────────────────────────────────────────────────────

    @GetMapping("/attendance")
    @Operation(summary = "Export attendance records to Excel (optional date range)")
    public ResponseEntity<byte[]> exportAttendance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end)
            throws IOException {
        byte[] data = exportService.exportAttendance(start, end);
        return buildExcelResponse(data, "attendance.xlsx");
    }

    @GetMapping("/attendance/member/{memberId}")
    @Operation(summary = "Export attendance history for a specific member")
    public ResponseEntity<byte[]> exportMemberAttendance(@PathVariable Long memberId) throws IOException {
        byte[] data = exportService.exportMemberAttendance(memberId);
        return buildExcelResponse(data, "attendance_member_" + memberId + ".xlsx");
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private ResponseEntity<byte[]> buildExcelResponse(byte[] data, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(data.length)
                .body(data);
    }
}