package com.recruitcrm.candidate.entity;

import com.recruitcrm.candidate.enums.SkillProficiency;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "candidate_skills", indexes = {
        @Index(name = "idx_candidate_skills_skill_candidate", columnList = "skill_id, candidate_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateSkill {

    @EmbeddedId
    private CandidateSkillId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("candidateId")
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("skillId")
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SkillProficiency proficiency = SkillProficiency.INTERMEDIATE;

    @Column(name = "years_used")
    private Integer yearsUsed;
}
