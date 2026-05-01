package com.gym.controller;

import com.gym.entity.Attendance;
import com.gym.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance", description = "Track member check-in and check-out")
public class AttendanceController {

    private final AttendanceService attendanceService;

    // ── QR scan entry point ───────────────────────────────────────────────────

    @PostMapping("/scan/{memberCode}")
    @Operation(summary = "QR code scan – auto check-in or check-out")
    public ResponseEntity<Attendance> scan(@PathVariable String memberCode) {
        return ResponseEntity.ok(attendanceService.scanQR(memberCode));
    }

    // ── Manual check-in / check-out ───────────────────────────────────────────

    @PostMapping("/checkin/{memberId}")
    @Operation(summary = "Manual check-in for a member")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<Attendance> manualCheckIn(@PathVariable Long memberId) {
        return ResponseEntity.ok(attendanceService.manualCheckIn(memberId));
    }

    @PostMapping("/checkout/{memberId}")
    @Operation(summary = "Manual check-out for a member")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<Attendance> manualCheckOut(@PathVariable Long memberId) {
        return ResponseEntity.ok(attendanceService.manualCheckOut(memberId));
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @GetMapping("/today")
    @Operation(summary = "Get all attendance records for today")
    public ResponseEntity<List<Attendance>> getTodayAttendance() {
        return ResponseEntity.ok(attendanceService.getTodayAttendance());
    }

    @GetMapping("/member/{memberId}")
    @Operation(summary = "Get full attendance history for a member")
    public ResponseEntity<List<Attendance>> getMemberAttendance(@PathVariable Long memberId) {
        return ResponseEntity.ok(attendanceService.getMemberAttendance(memberId));
    }

    @GetMapping("/range")
    @Operation(summary = "Get attendance records between two dates")
    public ResponseEntity<List<Attendance>> getAttendanceBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(attendanceService.getAttendanceBetween(start, end));
    }

    @GetMapping("/count/today")
    @Operation(summary = "Get today's attendance count")
    public ResponseEntity<Map<String, Long>> getTodayCount() {
        return ResponseEntity.ok(Map.of("count", attendanceService.getTodayCount()));
    }

    @GetMapping("/count/month")
    @Operation(summary = "Get this month's attendance count")
    public ResponseEntity<Map<String, Long>> getMonthlyCount() {
        return ResponseEntity.ok(Map.of("count", attendanceService.getMonthlyCount()));
    }

    @GetMapping("/stats/monthly")
    @Operation(summary = "Get monthly attendance stats for a given year")
    public ResponseEntity<List<Object[]>> getMonthlyStats(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getYear()}") int year) {
        return ResponseEntity.ok(attendanceService.getMonthlyAttendanceStats(year));
    }
}