package com.recruitcrm.candidate.repository;

import com.recruitcrm.candidate.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    Optional<Skill> findByName(String name);

    List<Skill> findAllByOrderByNameAsc();
}
