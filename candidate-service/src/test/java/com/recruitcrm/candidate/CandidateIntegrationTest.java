package com.recruitcrm.candidate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitcrm.candidate.dto.request.*;
import com.recruitcrm.candidate.entity.User;
import com.recruitcrm.candidate.enums.CandidateSource;
import com.recruitcrm.candidate.enums.CandidateStatus;
import com.recruitcrm.candidate.enums.SkillProficiency;
import com.recruitcrm.candidate.enums.UserRole;
import com.recruitcrm.candidate.repository.CandidateRepository;
import com.recruitcrm.candidate.repository.SkillRepository;
import com.recruitcrm.candidate.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CandidateIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User adminUser;
    private User candidateUser;
    private User otherCandidateUser;

    @BeforeEach
    void setUp() {
        candidateRepository.deleteAll();
        skillRepository.deleteAll();
        userRepository.deleteAll();

        adminUser = userRepository.save(User.builder()
                .email("admin@test.io")
                .passwordHash(passwordEncoder.encode("Admin@123"))
                .role(UserRole.ADMIN)
                .build());

        candidateUser = userRepository.save(User.builder()
                .email("alice@test.io")
                .passwordHash(passwordEncoder.encode("Alice@123"))
                .role(UserRole.CANDIDATE)
                .build());

        otherCandidateUser = userRepository.save(User.builder()
                .email("bob@test.io")
                .passwordHash(passwordEncoder.encode("Bob@123"))
                .role(UserRole.CANDIDATE)
                .build());
    }

    @Test
    void candidateCanSelfSubmitProfile_andCannotCreateDuplicate() throws Exception {
        CandidateRequest request = sampleCandidate("Alice", "Roy", "alice@test.io",
                "Bengaluru", "India", "4.5", "2200000", "INR", CandidateStatus.HIRED, CandidateSource.REFERRAL);

        // Candidate self-submits; status is forced to NEW and source is forced to PORTAL
        mockMvc.perform(post("/api/v1/candidates")
                        .header("X-User-Id", candidateUser.getId())
                        .header("X-User-Role", "CANDIDATE")
                        .header("X-User-Email", candidateUser.getEmail())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(candidateUser.getId().toString()))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.source").value("PORTAL"))
                .andExpect(jsonPath("$.skills", hasSize(2)));

        // Second submission by same candidate returns 409 Conflict
        CandidateRequest duplicate = sampleCandidate("Alice", "Roy", "alice2@test.io",
                "Bengaluru", "India", "4.5", "2200000", "INR", null, null);
        mockMvc.perform(post("/api/v1/candidates")
                        .header("X-User-Id", candidateUser.getId())
                        .header("X-User-Role", "CANDIDATE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict());
    }

    @Test
    void candidateCannotDeleteProfile_butAdminCanSoftDelete() throws Exception {
        UUID candidateId = createCandidateAs(candidateUser, "CANDIDATE",
                sampleCandidate("Alice", "Roy", "alice@test.io",
                        "Bengaluru", "India", "4.5", "2200000", "INR", null, null));

        // Candidate attempting to delete own profile gets 403 Forbidden
        mockMvc.perform(delete("/api/v1/candidates/{id}", candidateId)
                        .header("X-User-Id", candidateUser.getId())
                        .header("X-User-Role", "CANDIDATE"))
                .andExpect(status().isForbidden());

        // Another candidate cannot view Alice's profile
        mockMvc.perform(get("/api/v1/candidates/{id}", candidateId)
                        .header("X-User-Id", otherCandidateUser.getId())
                        .header("X-User-Role", "CANDIDATE"))
                .andExpect(status().isForbidden());

        // Admin soft-deletes candidate -> 204 No Content
        mockMvc.perform(delete("/api/v1/candidates/{id}", candidateId)
                        .header("X-User-Id", adminUser.getId())
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isNoContent());

        // Deleted candidate is no longer visible -> 404 Not Found
        mockMvc.perform(get("/api/v1/candidates/{id}", candidateId)
                        .header("X-User-Id", adminUser.getId())
                        .header("X-User-Role", "ADMIN"))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminSearchAndMultiCriteriaFilter_worksAccurately() throws Exception {
        createCandidateAs(adminUser, "ADMIN",
                sampleCandidate("Ananya", "Sharma", "ananya@test.io",
                        "Bengaluru", "India", "5.5", "2800000", "INR",
                        CandidateStatus.INTERVIEW, CandidateSource.PORTAL));

        CandidateRequest usCandidate = CandidateRequest.builder()
                .firstName("Marcus")
                .lastName("Chen")
                .email("marcus@test.io")
                .currentTitle("Frontend Engineer")
                .locationCity("San Francisco")
                .locationCountry("USA")
                .yearsOfExperience(new BigDecimal("3.0"))
                .expectedSalary(new BigDecimal("140000"))
                .currency("USD")
                .status(CandidateStatus.SCREENING)
                .source(CandidateSource.LINKEDIN)
                .skills(List.of(SkillItemRequest.builder().name("React").proficiency(SkillProficiency.EXPERT).build()))
                .build();
        createCandidateAs(adminUser, "ADMIN", usCandidate);

        // Filter by country + status + minExp + skills
        mockMvc.perform(get("/api/v1/candidates")
                        .header("X-User-Id", adminUser.getId())
                        .header("X-User-Role", "ADMIN")
                        .param("locationCountry", "India")
                        .param("status", "INTERVIEW")
                        .param("minExp", "5")
                        .param("skills", "java,spring boot")
                        .param("skillMatch", "ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value("ananya@test.io"));

        // Free-text search
        mockMvc.perform(get("/api/v1/candidates")
                        .header("X-User-Id", adminUser.getId())
                        .header("X-User-Role", "ADMIN")
                        .param("q", "frontend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].firstName").value("Marcus"));

        // Invalid range (minExp > maxExp) returns 400
        mockMvc.perform(get("/api/v1/candidates")
                        .header("X-User-Id", adminUser.getId())
                        .header("X-User-Role", "ADMIN")
                        .param("minExp", "10")
                        .param("maxExp", "2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("minExp")));
    }

    @Test
    void validationErrorsAndRegisterLoginFlow_workAsExpected() throws Exception {
        // Missing required fields -> 400 with fieldErrors
        mockMvc.perform(post("/api/v1/candidates")
                        .header("X-User-Id", adminUser.getId())
                        .header("X-User-Role", "ADMIN")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.lastName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        // Public registration + login returns JWT
        RegisterRequest register = RegisterRequest.builder()
                .email("newuser@test.io")
                .password("StrongPass123")
                .build();
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CANDIDATE"))
                .andExpect(jsonPath("$.token").isNotEmpty());

        LoginRequest login = LoginRequest.builder()
                .email("newuser@test.io")
                .password("StrongPass123")
                .build();
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    private UUID createCandidateAs(User user, String role, CandidateRequest request) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/candidates")
                        .header("X-User-Id", user.getId())
                        .header("X-User-Role", role)
                        .header("X-User-Email", user.getEmail())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return UUID.fromString(json.get("id").asText());
    }

    private CandidateRequest sampleCandidate(
            String first, String last, String email,
            String city, String country, String exp, String salary, String currency,
            CandidateStatus status, CandidateSource source
    ) {
        return CandidateRequest.builder()
                .firstName(first)
                .lastName(last)
                .email(email)
                .currentTitle("Backend Engineer")
                .locationCity(city)
                .locationCountry(country)
                .yearsOfExperience(new BigDecimal(exp))
                .expectedSalary(new BigDecimal(salary))
                .currency(currency)
                .status(status)
                .source(source)
                .skills(List.of(
                        SkillItemRequest.builder().name("Java").proficiency(SkillProficiency.EXPERT).yearsUsed(5).build(),
                        SkillItemRequest.builder().name("Spring Boot").proficiency(SkillProficiency.INTERMEDIATE).yearsUsed(3).build()
                ))
                .workExperiences(List.of(
                        WorkExperienceRequest.builder()
                                .companyName("Acme Corp")
                                .jobTitle("Software Engineer")
                                .startDate(LocalDate.of(2021, 1, 1))
                                .build()
                ))
                .build();
    }
}
