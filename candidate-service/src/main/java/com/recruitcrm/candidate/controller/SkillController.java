package com.recruitcrm.candidate.controller;

import com.recruitcrm.candidate.dto.response.SkillResponse;
import com.recruitcrm.candidate.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ENTERPRISE', 'CANDIDATE')")
    public ResponseEntity<List<SkillResponse>> listSkills() {
        return ResponseEntity.ok(skillService.listAllSkills());
    }
}
