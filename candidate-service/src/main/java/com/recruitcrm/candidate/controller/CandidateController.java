package com.recruitcrm.candidate.controller;

import com.recruitcrm.candidate.dto.request.CandidateFilterRequest;
import com.recruitcrm.candidate.dto.request.CandidateRequest;
import com.recruitcrm.candidate.dto.response.CandidateResponse;
import com.recruitcrm.candidate.dto.response.CandidateSummaryResponse;
import com.recruitcrm.candidate.dto.response.PageResponse;
import com.recruitcrm.candidate.enums.CandidateSource;
import com.recruitcrm.candidate.enums.CandidateStatus;
import com.recruitcrm.candidate.enums.SkillMatchMode;
import com.recruitcrm.candidate.security.AuthenticatedUser;
import com.recruitcrm.candidate.service.CandidateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    /**
     * Both ADMIN and CANDIDATE can create a candidate record:
     * - ADMIN: creates any candidate profile with full field control.
     * - CANDIDATE: submits their own profile (auto-linked to their account, status=NEW, source=PORTAL).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CANDIDATE')")
    public ResponseEntity<CandidateResponse> createCandidate(
            @Valid @RequestBody CandidateRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        CandidateResponse created = candidateService.createCandidate(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * View candidate detail by ID. ADMIN can view any; CANDIDATE can view only their own.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ENTERPRISE', 'CANDIDATE')")
    public ResponseEntity<CandidateResponse> getCandidateById(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ResponseEntity.ok(candidateService.getCandidateById(id, currentUser));
    }

    /**
     * Search & filter candidates with multiple criteria and pagination.
     * ADMIN searches across all active candidates; CANDIDATE sees only their own profile.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENTERPRISE', 'CANDIDATE')")
    public ResponseEntity<PageResponse<CandidateSummaryResponse>> searchCandidates(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) CandidateStatus status,
            @RequestParam(required = false) CandidateSource source,
            @RequestParam(required = false) String locationCountry,
            @RequestParam(required = false) String locationCity,
            @RequestParam(required = false) BigDecimal minExp,
            @RequestParam(required = false) BigDecimal maxExp,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) BigDecimal maxSalary,
            @RequestParam(required = false) List<String> skills,
            @RequestParam(required = false, defaultValue = "ALL") SkillMatchMode skillMatch,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        CandidateFilterRequest filter = CandidateFilterRequest.builder()
                .q(q)
                .status(status)
                .source(source)
                .locationCountry(locationCountry)
                .locationCity(locationCity)
                .minExp(minExp)
                .maxExp(maxExp)
                .minSalary(minSalary)
                .maxSalary(maxSalary)
                .skills(skills)
                .skillMatch(skillMatch)
                .build();

        return ResponseEntity.ok(candidateService.searchCandidates(filter, pageable, currentUser));
    }

    /**
     * Update candidate information. ADMIN can update any; CANDIDATE can update only their own
     * and cannot modify pipeline status or source.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CANDIDATE')")
    public ResponseEntity<CandidateResponse> updateCandidate(
            @PathVariable UUID id,
            @Valid @RequestBody CandidateRequest request,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ResponseEntity.ok(candidateService.updateCandidate(id, request, currentUser));
    }

    /**
     * Withdraw a candidate's own application (sets status to WITHDRAWN while preserving history).
     */
    @PostMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CandidateResponse> withdrawApplication(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        return ResponseEntity.ok(candidateService.withdrawApplication(id, currentUser));
    }

    /**
     * Soft-delete a candidate profile. Strictly restricted to ADMIN.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCandidate(
            @PathVariable UUID id,
            @AuthenticationPrincipal AuthenticatedUser currentUser
    ) {
        candidateService.deleteCandidate(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
