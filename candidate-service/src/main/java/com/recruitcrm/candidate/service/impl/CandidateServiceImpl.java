package com.recruitcrm.candidate.service.impl;

import com.recruitcrm.candidate.dto.request.CandidateFilterRequest;
import com.recruitcrm.candidate.dto.request.CandidateRequest;
import com.recruitcrm.candidate.dto.request.SkillItemRequest;
import com.recruitcrm.candidate.dto.request.WorkExperienceRequest;
import com.recruitcrm.candidate.dto.response.CandidateResponse;
import com.recruitcrm.candidate.dto.response.CandidateSummaryResponse;
import com.recruitcrm.candidate.dto.response.PageResponse;
import com.recruitcrm.candidate.entity.*;
import com.recruitcrm.candidate.enums.CandidateSource;
import com.recruitcrm.candidate.enums.CandidateStatus;
import com.recruitcrm.candidate.enums.SkillProficiency;
import com.recruitcrm.candidate.exception.ConflictException;
import com.recruitcrm.candidate.exception.ForbiddenException;
import com.recruitcrm.candidate.exception.InvalidRequestException;
import com.recruitcrm.candidate.exception.ResourceNotFoundException;
import com.recruitcrm.candidate.repository.CandidateRepository;
import com.recruitcrm.candidate.repository.SkillRepository;
import com.recruitcrm.candidate.repository.UserRepository;
import com.recruitcrm.candidate.repository.specification.CandidateSpecification;
import com.recruitcrm.candidate.security.AuthenticatedUser;
import com.recruitcrm.candidate.service.CandidateService;
import com.recruitcrm.candidate.util.CandidateMapper;
import com.recruitcrm.candidate.util.NormalizationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidateServiceImpl implements CandidateService {

    private static final int MAX_PAGE_SIZE = 100;

    private final CandidateRepository candidateRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public CandidateResponse createCandidate(CandidateRequest request, AuthenticatedUser currentUser) {
        String normalizedEmail = NormalizationUtil.normalizeEmail(request.getEmail());
        validateWorkExperiences(request);

        if (candidateRepository.existsByEmailIgnoreCaseAndDeletedFalse(normalizedEmail)) {
            throw new ConflictException("An active candidate with email '" + normalizedEmail + "' already exists");
        }

        if (currentUser.isEnterprise()) {
            throw new ForbiddenException("Enterprise users have read-only access and cannot create candidates");
        }

        User linkedUser = null;
        CandidateStatus status;
        CandidateSource source;

        if (currentUser.isCandidate()) {
            // Self-service submission: candidate creates their own profile
            if (candidateRepository.existsByUserIdAndDeletedFalse(currentUser.id())) {
                throw new ConflictException("You have already submitted a candidate profile. Please update it instead.");
            }
            linkedUser = userRepository.findById(currentUser.id())
                    .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
            status = CandidateStatus.NEW;
            source = CandidateSource.PORTAL;
        } else {
            // Admin creation: may optionally link to a user and set status/source
            if (request.getUserId() != null) {
                if (candidateRepository.existsByUserIdAndDeletedFalse(request.getUserId())) {
                    throw new ConflictException("User '" + request.getUserId() + "' is already linked to an active candidate profile");
                }
                linkedUser = userRepository.findById(request.getUserId())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));
            }
            status = request.getStatus() != null ? request.getStatus() : CandidateStatus.NEW;
            source = request.getSource() != null ? request.getSource() : CandidateSource.DIRECT;
        }

        Candidate candidate = Candidate.builder()
                .user(linkedUser)
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(normalizedEmail)
                .phone(trimToNull(request.getPhone()))
                .currentTitle(trimToNull(request.getCurrentTitle()))
                .currentCompany(trimToNull(request.getCurrentCompany()))
                .locationCity(trimToNull(request.getLocationCity()))
                .locationCountry(trimToNull(request.getLocationCountry()))
                .yearsOfExperience(request.getYearsOfExperience())
                .expectedSalary(request.getExpectedSalary())
                .currency(NormalizationUtil.normalizeCurrency(request.getCurrency()))
                .status(status)
                .source(source)
                .resumeUrl(trimToNull(request.getResumeUrl()))
                .summary(trimToNull(request.getSummary()))
                .build();

        Candidate saved = candidateRepository.saveAndFlush(candidate);
        applySkills(saved, request.getSkills());
        applyWorkExperiences(saved, request.getWorkExperiences());
        saved = candidateRepository.save(saved);

        return CandidateMapper.toDetailResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateResponse getCandidateById(UUID id, AuthenticatedUser currentUser) {
        Candidate candidate = findActiveCandidate(id);
        enforceOwnershipOrAdmin(candidate, currentUser);
        return CandidateMapper.toDetailResponse(candidate);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CandidateSummaryResponse> searchCandidates(
            CandidateFilterRequest filter,
            Pageable pageable,
            AuthenticatedUser currentUser
    ) {
        validateFilterRanges(filter);
        Pageable cappedPageable = capPageSize(pageable);

        // Candidates can only query their own profile; Admins can search everyone
        UUID ownerUserId = currentUser.isCandidate() ? currentUser.id() : null;
        Specification<Candidate> spec = CandidateSpecification.withFilters(filter, ownerUserId);

        Page<CandidateSummaryResponse> page = candidateRepository.findAll(spec, cappedPageable)
                .map(CandidateMapper::toSummaryResponse);

        return CandidateMapper.toPageResponse(page);
    }

    @Override
    @Transactional
    public CandidateResponse updateCandidate(UUID id, CandidateRequest request, AuthenticatedUser currentUser) {
        if (currentUser.isEnterprise()) {
            throw new ForbiddenException("Enterprise users have read-only access and cannot modify candidates");
        }
        Candidate candidate = findActiveCandidate(id);
        enforceOwnershipOrAdmin(candidate, currentUser);
        validateWorkExperiences(request);

        String normalizedEmail = NormalizationUtil.normalizeEmail(request.getEmail());
        if (candidateRepository.existsByEmailIgnoreCaseAndDeletedFalseAndIdNot(normalizedEmail, id)) {
            throw new ConflictException("Another active candidate already uses email '" + normalizedEmail + "'");
        }

        candidate.setFirstName(request.getFirstName().trim());
        candidate.setLastName(request.getLastName().trim());
        candidate.setEmail(normalizedEmail);
        candidate.setPhone(trimToNull(request.getPhone()));
        candidate.setCurrentTitle(trimToNull(request.getCurrentTitle()));
        candidate.setCurrentCompany(trimToNull(request.getCurrentCompany()));
        candidate.setLocationCity(trimToNull(request.getLocationCity()));
        candidate.setLocationCountry(trimToNull(request.getLocationCountry()));
        candidate.setYearsOfExperience(request.getYearsOfExperience());
        candidate.setExpectedSalary(request.getExpectedSalary());
        candidate.setCurrency(NormalizationUtil.normalizeCurrency(request.getCurrency()));
        candidate.setResumeUrl(trimToNull(request.getResumeUrl()));
        candidate.setSummary(trimToNull(request.getSummary()));

        // Only ADMIN may modify pipeline status or source
        if (currentUser.isAdmin()) {
            if (request.getStatus() != null) {
                candidate.setStatus(request.getStatus());
            }
            if (request.getSource() != null) {
                candidate.setSource(request.getSource());
            }
        }

        candidate.clearSkills();
        candidate.clearWorkExperiences();
        candidateRepository.flush();

        applySkills(candidate, request.getSkills());
        applyWorkExperiences(candidate, request.getWorkExperiences());
        Candidate updated = candidateRepository.save(candidate);

        return CandidateMapper.toDetailResponse(updated);
    }

    @Override
    @Transactional
    public CandidateResponse withdrawApplication(UUID id, AuthenticatedUser currentUser) {
        if (!currentUser.isCandidate()) {
            throw new ForbiddenException("Only candidates can withdraw their own application");
        }
        Candidate candidate = findActiveCandidate(id);
        UUID ownerId = candidate.getUser() != null ? candidate.getUser().getId() : null;
        if (!currentUser.id().equals(ownerId)) {
            throw new ForbiddenException("You can only withdraw your own application");
        }
        candidate.setStatus(CandidateStatus.WITHDRAWN);
        Candidate saved = candidateRepository.save(candidate);
        return CandidateMapper.toDetailResponse(saved);
    }

    @Override
    @Transactional
    public void deleteCandidate(UUID id, AuthenticatedUser currentUser) {
        if (!currentUser.isAdmin()) {
            throw new ForbiddenException("Only administrators are allowed to delete candidate profiles");
        }

        Candidate candidate = findActiveCandidate(id);
        candidate.setDeleted(true);
        candidate.setDeletedAt(Instant.now());
        candidateRepository.save(candidate);
    }

    private Candidate findActiveCandidate(UUID id) {
        return candidateRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + id));
    }

    private void enforceOwnershipOrAdmin(Candidate candidate, AuthenticatedUser currentUser) {
        if (currentUser.isPrivilegedRecruiter()) {
            return;
        }
        UUID ownerId = candidate.getUser() != null ? candidate.getUser().getId() : null;
        if (!currentUser.id().equals(ownerId)) {
            throw new ForbiddenException("You do not have permission to access this candidate profile");
        }
    }

    private void applySkills(Candidate candidate, java.util.List<SkillItemRequest> skillRequests) {
        if (skillRequests == null || skillRequests.isEmpty()) {
            return;
        }
        Set<String> seen = new HashSet<>();
        for (SkillItemRequest item : skillRequests) {
            String normalizedName = NormalizationUtil.normalizeSkillName(item.getName());
            if (normalizedName == null || normalizedName.isBlank() || !seen.add(normalizedName)) {
                continue;
            }
            Skill skill = skillRepository.findByName(normalizedName)
                    .orElseGet(() -> skillRepository.save(Skill.builder().name(normalizedName).build()));

            CandidateSkill cs = CandidateSkill.builder()
                    .id(new CandidateSkillId(candidate.getId(), skill.getId()))
                    .candidate(candidate)
                    .skill(skill)
                    .proficiency(item.getProficiency() != null ? item.getProficiency() : SkillProficiency.INTERMEDIATE)
                    .yearsUsed(item.getYearsUsed())
                    .build();
            candidate.addSkill(cs);
        }
    }

    private void applyWorkExperiences(Candidate candidate, java.util.List<WorkExperienceRequest> expRequests) {
        if (expRequests == null || expRequests.isEmpty()) {
            return;
        }
        for (WorkExperienceRequest item : expRequests) {
            WorkExperience exp = WorkExperience.builder()
                    .companyName(item.getCompanyName().trim())
                    .jobTitle(item.getJobTitle().trim())
                    .startDate(item.getStartDate())
                    .endDate(item.getEndDate())
                    .description(trimToNull(item.getDescription()))
                    .build();
            candidate.addWorkExperience(exp);
        }
    }

    private void validateWorkExperiences(CandidateRequest request) {
        if (request.getWorkExperiences() == null) {
            return;
        }
        for (WorkExperienceRequest exp : request.getWorkExperiences()) {
            if (exp.getEndDate() != null && exp.getEndDate().isBefore(exp.getStartDate())) {
                throw new InvalidRequestException(
                        "Work experience end date cannot be before start date for company '" + exp.getCompanyName() + "'"
                );
            }
        }
    }

    private void validateFilterRanges(CandidateFilterRequest filter) {
        if (filter == null) {
            return;
        }
        if (filter.getMinExp() != null && filter.getMaxExp() != null
                && filter.getMinExp().compareTo(filter.getMaxExp()) > 0) {
            throw new InvalidRequestException("minExp cannot be greater than maxExp");
        }
        if (filter.getMinSalary() != null && filter.getMaxSalary() != null
                && filter.getMinSalary().compareTo(filter.getMaxSalary()) > 0) {
            throw new InvalidRequestException("minSalary cannot be greater than maxSalary");
        }
    }

    private Pageable capPageSize(Pageable pageable) {
        int size = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
        return PageRequest.of(Math.max(pageable.getPageNumber(), 0), size, pageable.getSort());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
