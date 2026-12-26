package com.recruitcrm.candidate.dto.request;

import com.recruitcrm.candidate.enums.CandidateSource;
import com.recruitcrm.candidate.enums.CandidateStatus;
import com.recruitcrm.candidate.enums.SkillMatchMode;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateFilterRequest {

    private String q;
    private CandidateStatus status;
    private CandidateSource source;
    private String locationCountry;
    private String locationCity;
    private BigDecimal minExp;
    private BigDecimal maxExp;
    private BigDecimal minSalary;
    private BigDecimal maxSalary;
    private List<String> skills;
    private SkillMatchMode skillMatch;
}
