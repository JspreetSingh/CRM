package com.recruitcrm.candidate.config;

import com.recruitcrm.candidate.entity.*;
import com.recruitcrm.candidate.enums.CandidateSource;
import com.recruitcrm.candidate.enums.CandidateStatus;
import com.recruitcrm.candidate.enums.SkillProficiency;
import com.recruitcrm.candidate.enums.UserRole;
import com.recruitcrm.candidate.repository.CandidateRepository;
import com.recruitcrm.candidate.repository.SkillRepository;
import com.recruitcrm.candidate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Seeds sample users, skills, and candidates on first startup for easy demoing.
 * Disabled in tests via app.seed.enabled=false.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final CandidateRepository candidateRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // Always ensure demo enterprise user exists (safe for already-populated Supabase DBs)
        if (!userRepository.existsByEmailIgnoreCase("enterprise@recruitcrm.io")) {
            userRepository.save(User.builder()
                    .email("enterprise@recruitcrm.io")
                    .passwordHash(passwordEncoder.encode("Enterprise@123"))
                    .role(UserRole.ENTERPRISE)
                    .build());
            log.info("Seeded demo enterprise account: enterprise@recruitcrm.io");
        }

        if (userRepository.count() > 1) {
            return;
        }

        User admin = userRepository.save(User.builder()
                .email("admin@recruitcrm.io")
                .passwordHash(passwordEncoder.encode("Admin@123"))
                .role(UserRole.ADMIN)
                .build());

        User candidateUser = userRepository.save(User.builder()
                .email("ananya.sharma@example.com")
                .passwordHash(passwordEncoder.encode("Candidate@123"))
                .role(UserRole.CANDIDATE)
                .build());

        Skill java = getOrCreateSkill("java");
        Skill springBoot = getOrCreateSkill("spring boot");
        Skill postgresql = getOrCreateSkill("postgresql");
        Skill docker = getOrCreateSkill("docker");
        Skill react = getOrCreateSkill("react");
        Skill aws = getOrCreateSkill("aws");

        Candidate c1 = Candidate.builder()
                .user(candidateUser)
                .firstName("Ananya")
                .lastName("Sharma")
                .email("ananya.sharma@example.com")
                .phone("+91-9876543210")
                .currentTitle("Senior Backend Engineer")
                .currentCompany("FinTech Labs")
                .locationCity("Bengaluru")
                .locationCountry("India")
                .yearsOfExperience(new BigDecimal("5.5"))
                .expectedSalary(new BigDecimal("2800000"))
                .currency("INR")
                .status(CandidateStatus.INTERVIEW)
                .source(CandidateSource.PORTAL)
                .summary("Distributed systems engineer specializing in Java 21, Spring Boot microservices, and PostgreSQL.")
                .build();
        c1 = candidateRepository.saveAndFlush(c1);
        addSkill(c1, java, SkillProficiency.EXPERT, 5);
        addSkill(c1, springBoot, SkillProficiency.EXPERT, 4);
        addSkill(c1, postgresql, SkillProficiency.INTERMEDIATE, 4);
        c1.addWorkExperience(WorkExperience.builder()
                .companyName("FinTech Labs")
                .jobTitle("Senior Backend Engineer")
                .startDate(LocalDate.of(2022, 3, 1))
                .description("Designed high-throughput payment APIs handling 5k req/s.")
                .build());
        candidateRepository.save(c1);

        Candidate c2 = Candidate.builder()
                .firstName("Marcus")
                .lastName("Chen")
                .email("marcus.chen@example.com")
                .phone("+1-415-555-0192")
                .currentTitle("Full Stack Developer")
                .currentCompany("CloudScale Inc")
                .locationCity("San Francisco")
                .locationCountry("USA")
                .yearsOfExperience(new BigDecimal("4.0"))
                .expectedSalary(new BigDecimal("145000"))
                .currency("USD")
                .status(CandidateStatus.SCREENING)
                .source(CandidateSource.LINKEDIN)
                .summary("Full stack engineer building cloud-native SaaS products with Spring Boot, React, and AWS.")
                .build();
        c2 = candidateRepository.saveAndFlush(c2);
        addSkill(c2, java, SkillProficiency.INTERMEDIATE, 4);
        addSkill(c2, react, SkillProficiency.EXPERT, 3);
        addSkill(c2, aws, SkillProficiency.INTERMEDIATE, 3);
        candidateRepository.save(c2);

        Candidate c3 = Candidate.builder()
                .firstName("Priya")
                .lastName("Nair")
                .email("priya.nair@example.com")
                .phone("+91-9123456789")
                .currentTitle("Platform Engineer")
                .currentCompany("DataMesh Systems")
                .locationCity("Pune")
                .locationCountry("India")
                .yearsOfExperience(new BigDecimal("7.0"))
                .expectedSalary(new BigDecimal("3500000"))
                .currency("INR")
                .status(CandidateStatus.OFFERED)
                .source(CandidateSource.REFERRAL)
                .summary("Focused on API gateways, container orchestration, and resilient Java backend services.")
                .build();
        c3 = candidateRepository.saveAndFlush(c3);
        addSkill(c3, java, SkillProficiency.EXPERT, 7);
        addSkill(c3, springBoot, SkillProficiency.EXPERT, 5);
        addSkill(c3, docker, SkillProficiency.EXPERT, 5);
        addSkill(c3, aws, SkillProficiency.EXPERT, 4);
        candidateRepository.save(c3);

        log.info("Seeded {} users and {} candidates (admin: {})",
                userRepository.count(), List.of(c1, c2, c3).size(), admin.getEmail());
    }

    private Skill getOrCreateSkill(String name) {
        return skillRepository.findByName(name)
                .orElseGet(() -> skillRepository.save(Skill.builder().name(name).build()));
    }

    private void addSkill(Candidate candidate, Skill skill, SkillProficiency proficiency, int yearsUsed) {
        candidate.addSkill(CandidateSkill.builder()
                .id(new CandidateSkillId(candidate.getId(), skill.getId()))
                .candidate(candidate)
                .skill(skill)
                .proficiency(proficiency)
                .yearsUsed(yearsUsed)
                .build());
    }
}
