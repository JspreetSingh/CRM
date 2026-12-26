package com.recruitcrm.candidate.dto.request;

import com.recruitcrm.candidate.enums.SkillProficiency;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillItemRequest {

    @NotBlank(message = "Skill name is required")
    @Size(max = 80, message = "Skill name must not exceed 80 characters")
    private String name;

    private SkillProficiency proficiency;

    @Min(value = 0, message = "Years used cannot be negative")
    @Max(value = 60, message = "Years used seems unrealistic")
    private Integer yearsUsed;
}
