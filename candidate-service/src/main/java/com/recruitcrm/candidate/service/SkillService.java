package com.recruitcrm.candidate.service;

import com.recruitcrm.candidate.dto.response.SkillResponse;

import java.util.List;

public interface SkillService {

    List<SkillResponse> listAllSkills();
}
