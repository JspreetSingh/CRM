package com.recruitcrm.candidate.service;

import com.recruitcrm.candidate.dto.request.CandidateFilterRequest;
import com.recruitcrm.candidate.dto.request.CandidateRequest;
import com.recruitcrm.candidate.dto.response.CandidateResponse;
import com.recruitcrm.candidate.dto.response.CandidateSummaryResponse;
import com.recruitcrm.candidate.dto.response.PageResponse;
import com.recruitcrm.candidate.security.AuthenticatedUser;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CandidateService {

    CandidateResponse createCandidate(CandidateRequest request, AuthenticatedUser currentUser);

    CandidateResponse getCandidateById(UUID id, AuthenticatedUser currentUser);

    PageResponse<CandidateSummaryResponse> searchCandidates(
            CandidateFilterRequest filter,
            Pageable pageable,
            AuthenticatedUser currentUser
    );

    CandidateResponse updateCandidate(UUID id, CandidateRequest request, AuthenticatedUser currentUser);

    CandidateResponse withdrawApplication(UUID id, AuthenticatedUser currentUser);

    void deleteCandidate(UUID id, AuthenticatedUser currentUser);
}
