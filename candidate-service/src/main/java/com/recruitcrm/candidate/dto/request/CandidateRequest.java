package com.recruitcrm.candidate.dto.request;

import com.recruitcrm.candidate.enums.CandidateSource;
import com.recruitcrm.candidate.enums.CandidateStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateRequest {

    /**
     * Optional: ADMIN may link the candidate profile to an existing USER account.
     * Ignored when a CANDIDATE submits their own profile (always linked to themselves).
     */
    private UUID userId;

    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 180)
    private String email;

    @Size(max = 30)
    private String phone;

    @Size(max = 150)
    private String currentTitle;

    @Size(max = 150)
    private String currentCompany;

    @Size(max = 100)
    private String locationCity;

    @Size(max = 100)
    private String locationCountry;

    @DecimalMin(value = "0.0", message = "Years of experience cannot be negative")
    @DecimalMax(value = "60.0", message = "Years of experience must not exceed 60")
    private BigDecimal yearsOfExperience;

    @DecimalMin(value = "0.0", message = "Expected salary cannot be negative")
    private BigDecimal expectedSalary;

    @Size(max = 10)
    private String currency;

    /**
     * Managed by ADMIN. Forced to NEW when a CANDIDATE submits their own profile.
     */
    private CandidateStatus status;

    /**
     * Managed by ADMIN. Forced to PORTAL when a CANDIDATE submits their own profile.
     */
    private CandidateSource source;

    @Size(max = 500)
    private String resumeUrl;

    @Size(max = 4000)
    private String summary;

    @Valid
    @Builder.Default
    private List<SkillItemRequest> skills = new ArrayList<>();

    @Valid
    @Builder.Default
    private List<WorkExperienceRequest> workExperiences = new ArrayList<>();
}
