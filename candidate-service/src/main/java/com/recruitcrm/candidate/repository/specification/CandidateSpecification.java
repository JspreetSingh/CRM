package com.recruitcrm.candidate.repository.specification;

import com.recruitcrm.candidate.dto.request.CandidateFilterRequest;
import com.recruitcrm.candidate.entity.Candidate;
import com.recruitcrm.candidate.entity.CandidateSkill;
import com.recruitcrm.candidate.entity.Skill;
import com.recruitcrm.candidate.enums.SkillMatchMode;
import com.recruitcrm.candidate.util.NormalizationUtil;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Dynamic JPA Specifications for searching and multi-criteria filtering of candidates.
 * Always filters out soft-deleted records.
 */
public final class CandidateSpecification {

    private CandidateSpecification() {
    }

    public static Specification<Candidate> withFilters(CandidateFilterRequest filter, UUID ownerUserId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Exclude soft-deleted candidates
            predicates.add(cb.isFalse(root.get("deleted")));

            // Row-level security for CANDIDATE role: only view own record
            if (ownerUserId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), ownerUserId));
            }

            if (filter == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            // Free-text search across key text fields
            if (filter.getQ() != null && !filter.getQ().isBlank()) {
                String pattern = "%" + filter.getQ().trim().toLowerCase() + "%";
                Predicate firstNameMatch = cb.like(cb.lower(root.get("firstName")), pattern);
                Predicate lastNameMatch = cb.like(cb.lower(root.get("lastName")), pattern);
                Predicate emailMatch = cb.like(cb.lower(root.get("email")), pattern);
                Predicate titleMatch = cb.like(cb.lower(cb.coalesce(root.get("currentTitle"), "")), pattern);
                Predicate companyMatch = cb.like(cb.lower(cb.coalesce(root.get("currentCompany"), "")), pattern);
                Predicate summaryMatch = cb.like(cb.lower(cb.coalesce(root.get("summary"), "")), pattern);
                predicates.add(cb.or(firstNameMatch, lastNameMatch, emailMatch, titleMatch, companyMatch, summaryMatch));
            }

            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }

            if (filter.getSource() != null) {
                predicates.add(cb.equal(root.get("source"), filter.getSource()));
            }

            if (filter.getLocationCountry() != null && !filter.getLocationCountry().isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("locationCountry")),
                        filter.getLocationCountry().trim().toLowerCase()
                ));
            }

            if (filter.getLocationCity() != null && !filter.getLocationCity().isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("locationCity")),
                        filter.getLocationCity().trim().toLowerCase()
                ));
            }

            if (filter.getMinExp() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("yearsOfExperience"), filter.getMinExp()));
            }

            if (filter.getMaxExp() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("yearsOfExperience"), filter.getMaxExp()));
            }

            if (filter.getMinSalary() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("expectedSalary"), filter.getMinSalary()));
            }

            if (filter.getMaxSalary() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("expectedSalary"), filter.getMaxSalary()));
            }

            // Skill filtering supporting ANY or ALL semantics without inflating result rows
            List<String> normalizedSkills = NormalizationUtil.normalizeSkillList(filter.getSkills());
            if (!normalizedSkills.isEmpty()) {
                SkillMatchMode mode = filter.getSkillMatch() != null ? filter.getSkillMatch() : SkillMatchMode.ALL;
                if (mode == SkillMatchMode.ANY) {
                    Subquery<UUID> subquery = query.subquery(UUID.class);
                    Root<CandidateSkill> cs = subquery.from(CandidateSkill.class);
                    Join<CandidateSkill, Skill> s = cs.join("skill");
                    subquery.select(cs.get("candidate").get("id"))
                            .where(
                                    cb.equal(cs.get("candidate").get("id"), root.get("id")),
                                    s.get("name").in(normalizedSkills)
                            );
                    predicates.add(cb.exists(subquery));
                } else {
                    for (String skillName : normalizedSkills) {
                        Subquery<UUID> subquery = query.subquery(UUID.class);
                        Root<CandidateSkill> cs = subquery.from(CandidateSkill.class);
                        Join<CandidateSkill, Skill> s = cs.join("skill");
                        subquery.select(cs.get("candidate").get("id"))
                                .where(
                                        cb.equal(cs.get("candidate").get("id"), root.get("id")),
                                        cb.equal(s.get("name"), skillName)
                                );
                        predicates.add(cb.exists(subquery));
                    }
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
