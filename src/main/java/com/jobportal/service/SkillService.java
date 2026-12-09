package com.jobportal.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.entity.Skill;
import com.jobportal.repository.SkillRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;
    public SkillService(SkillRepository skillRepository) {
    	this.skillRepository=skillRepository;
    }

    /** Returns existing skills, and creates any that don't exist yet. */
    @Transactional
    public Set<Skill> findOrCreateSkills(Set<String> skillNames) {
        Set<Skill> result = new HashSet<>();
        if (skillNames == null) {
            return result;
        }
        for (String rawName : skillNames) {
            String name = rawName == null ? "" : rawName.trim();
            if (name.isEmpty()) {
                continue;
            }
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> {
                        Skill newSkill = new Skill();
                        newSkill.setName(name);
                        return skillRepository.save(newSkill);
                    });
            result.add(skill);
        }
        return result;
    }
}