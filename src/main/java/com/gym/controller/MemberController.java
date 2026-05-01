package com.gym.controller;

import com.gym.dto.MemberDTO;
import com.gym.entity.Member;
import com.gym.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
@Tag(name = "Members", description = "Manage gym members")
public class MemberController {

    private final MemberService memberService;

    // ── Create ────────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Add a new member")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<MemberDTO> createMember(@Valid @RequestBody MemberDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.createMember(dto));
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Get all members")
    public ResponseEntity<List<MemberDTO>> getAllMembers() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get member by ID")
    public ResponseEntity<MemberDTO> getMemberById(@PathVariable Long id) {
        return ResponseEntity.ok(memberService.getMemberById(id));
    }

    @GetMapping("/code/{memberCode}")
    @Operation(summary = "Get member by member code")
    public ResponseEntity<MemberDTO> getMemberByCode(@PathVariable String memberCode) {
        return ResponseEntity.ok(memberService.getMemberByCode(memberCode));
    }

    @GetMapping("/search")
    @Operation(summary = "Search members by name, email, phone or code")
    public ResponseEntity<List<MemberDTO>> searchMembers(
            @Parameter(description = "Search query") @RequestParam String query) {
        return ResponseEntity.ok(memberService.searchMembers(query));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get members by status")
    public ResponseEntity<List<MemberDTO>> getMembersByStatus(@PathVariable Member.MemberStatus status) {
        return ResponseEntity.ok(memberService.getMembersByStatus(status));
    }

    // ── Update ────────────────────────────────────────────────────────────────

    @PutMapping("/{id}")
    @Operation(summary = "Update member details")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<MemberDTO> updateMember(
            @PathVariable Long id,
            @RequestBody MemberDTO dto) {
        return ResponseEntity.ok(memberService.updateMember(id, dto));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update member status (ACTIVE/INACTIVE/SUSPENDED)")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<MemberDTO> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Member.MemberStatus status = Member.MemberStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(memberService.updateStatus(id, status));
    }

    @PatchMapping("/{id}/renew")
    @Operation(summary = "Renew membership with a new plan")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<MemberDTO> renewMembership(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        Member.MembershipPlan plan = Member.MembershipPlan.valueOf(body.get("plan").toUpperCase());
        return ResponseEntity.ok(memberService.renewMembership(id, plan));
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a member")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<Map<String, String>> deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.ok(Map.of("message", "Member deleted successfully"));
    }

    // ── QR Code ───────────────────────────────────────────────────────────────

    @GetMapping("/qr/{memberCode}")
    @Operation(summary = "Get member QR code image (PNG)")
    public ResponseEntity<byte[]> getMemberQRCode(@PathVariable String memberCode) {
        byte[] qrBytes = memberService.getMemberQRCode(memberCode);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"qr_" + memberCode + ".png\"")
                .contentType(MediaType.IMAGE_PNG)
                .body(qrBytes);
    }
}