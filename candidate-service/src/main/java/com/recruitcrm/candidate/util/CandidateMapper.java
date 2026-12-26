package com.recruitcrm.candidate.util;

import com.recruitcrm.candidate.dto.response.*;
import com.recruitcrm.candidate.entity.Candidate;
import com.recruitcrm.candidate.entity.CandidateSkill;
import com.recruitcrm.candidate.entity.WorkExperience;
import org.springframework.data.domain.Page;

import java.util.Comparator;
import java.util.List;

/**
 * Stateless mapper converting Candidate entities to response DTOs.
 */
public final class CandidateMapper {

    private CandidateMapper() {
    }

    public static CandidateResponse toDetailResponse(Candidate candidate) {
        List<SkillResponse> skills = candidate.getSkills().stream()
                .sorted(Comparator.comparing(cs -> cs.getSkill().getName()))
                .map(CandidateMapper::toSkillResponse)
                .toList();

        List<WorkExperienceResponse> experiences = candidate.getWorkExperiences().stream()
                .sorted(Comparator.comparing(WorkExperience::getStartDate).reversed())
                .map(CandidateMapper::toWorkExperienceResponse)
                .toList();

        return CandidateResponse.builder()
                .id(candidate.getId())
                .userId(candidate.getUser() != null ? candidate.getUser().getId() : null)
                .firstName(candidate.getFirstName())
                .lastName(candidate.getLastName())
                .email(candidate.getEmail())
                .phone(candidate.getPhone())
                .currentTitle(candidate.getCurrentTitle())
                .currentCompany(candidate.getCurrentCompany())
                .locationCity(candidate.getLocationCity())
                .locationCountry(candidate.getLocationCountry())
                .yearsOfExperience(candidate.getYearsOfExperience())
                .expectedSalary(candidate.getExpectedSalary())
                .currency(candidate.getCurrency())
                .status(candidate.getStatus())
                .source(candidate.getSource())
                .resumeUrl(candidate.getResumeUrl())
                .summary(candidate.getSummary())
                .skills(skills)
                .workExperiences(experiences)
                .version(candidate.getVersion())
                .createdAt(candidate.getCreatedAt())
                .updatedAt(candidate.getUpdatedAt())
                .build();
    }

    public static CandidateSummaryResponse toSummaryResponse(Candidate candidate) {
        List<String> skillNames = candidate.getSkills().stream()
                .map(cs -> cs.getSkill().getName())
                .sorted()
                .toList();

        return CandidateSummaryResponse.builder()
                .id(candidate.getId())
                .firstName(candidate.getFirstName())
                .lastName(candidate.getLastName())
                .email(candidate.getEmail())
                .currentTitle(candidate.getCurrentTitle())
                .currentCompany(candidate.getCurrentCompany())
                .locationCity(candidate.getLocationCity())
                .locationCountry(candidate.getLocationCountry())
                .yearsOfExperience(candidate.getYearsOfExperience())
                .expectedSalary(candidate.getExpectedSalary())
                .currency(candidate.getCurrency())
                .status(candidate.getStatus())
                .source(candidate.getSource())
                .skills(skillNames)
                .createdAt(candidate.getCreatedAt())
                .updatedAt(candidate.getUpdatedAt())
                .build();
    }

    public static SkillResponse toSkillResponse(CandidateSkill cs) {
        return SkillResponse.builder()
                .id(cs.getSkill().getId())
                .name(cs.getSkill().getName())
                .proficiency(cs.getProficiency())
                .yearsUsed(cs.getYearsUsed())
                .build();
    }

    public static WorkExperienceResponse toWorkExperienceResponse(WorkExperience exp) {
        return WorkExperienceResponse.builder()
                .id(exp.getId())
                .companyName(exp.getCompanyName())
                .jobTitle(exp.getJobTitle())
                .startDate(exp.getStartDate())
                .endDate(exp.getEndDate())
                .description(exp.getDescription())
                .build();
    }

    public static <T> PageResponse<T> toPageResponse(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
