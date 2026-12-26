package com.recruitcrm.candidate.service.impl;

import com.recruitcrm.candidate.dto.response.SkillResponse;
import com.recruitcrm.candidate.repository.SkillRepository;
import com.recruitcrm.candidate.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponse> listAllSkills() {
        return skillRepository.findAllByOrderByNameAsc().stream()
                .map(skill -> SkillResponse.builder()
                        .id(skill.getId())
                        .name(skill.getName())
                        .build())
                .toList();
    }
}
