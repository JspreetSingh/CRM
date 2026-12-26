package com.recruitcrm.candidate.repository;

import com.recruitcrm.candidate.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface CandidateRepository extends JpaRepository<Candidate, UUID>, JpaSpecificationExecutor<Candidate> {

    Optional<Candidate> findByIdAndDeletedFalse(UUID id);

    Optional<Candidate> findByUserIdAndDeletedFalse(UUID userId);

    boolean existsByEmailIgnoreCaseAndDeletedFalse(String email);

    boolean existsByEmailIgnoreCaseAndDeletedFalseAndIdNot(String email, UUID id);

    boolean existsByUserIdAndDeletedFalse(UUID userId);
}
