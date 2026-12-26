package com.recruitcrm.candidate.dto.response;

import com.recruitcrm.candidate.enums.CandidateSource;
import com.recruitcrm.candidate.enums.CandidateStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateResponse {
    private UUID id;
    private UUID userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String currentTitle;
    private String currentCompany;
    private String locationCity;
    private String locationCountry;
    private BigDecimal yearsOfExperience;
    private BigDecimal expectedSalary;
    private String currency;
    private CandidateStatus status;
    private CandidateSource source;
    private String resumeUrl;
    private String summary;
    private List<SkillResponse> skills;
    private List<WorkExperienceResponse> workExperiences;
    private Long version;
    private Instant createdAt;
    private Instant updatedAt;
}
