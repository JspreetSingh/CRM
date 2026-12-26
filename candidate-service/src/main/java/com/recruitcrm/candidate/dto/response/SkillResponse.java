package com.recruitcrm.candidate.dto.response;

import com.recruitcrm.candidate.enums.SkillProficiency;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillResponse {
    private Long id;
    private String name;
    private SkillProficiency proficiency;
    private Integer yearsUsed;
}
