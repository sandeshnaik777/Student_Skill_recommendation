package com.skillrec.service;

import com.skillrec.dto.SkillRequest;
import com.skillrec.dto.SkillResponse;
import com.skillrec.entity.Skill;
import com.skillrec.entity.Student;
import com.skillrec.repository.SkillRepository;
import com.skillrec.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SkillService {

    private final SkillRepository skillRepository;
    private final StudentRepository studentRepository;

    public SkillResponse addSkill(Long studentId, SkillRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Check if skill already exists
        if (skillRepository.existsByStudentAndSkillNameIgnoreCase(student, request.getSkillName())) {
            throw new RuntimeException("Skill already added");
        }

        Skill skill = Skill.builder()
                .student(student)
                .skillName(request.getSkillName())
                .proficiencyLevel(request.getProficiencyLevel())
                .description(request.getDescription())
                .category(request.getCategory())
                .isVerified(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        skill = skillRepository.save(skill);
        return mapToResponse(skill);
    }

    public SkillResponse updateSkill(Long skillId, SkillRequest request) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setSkillName(request.getSkillName());
        skill.setProficiencyLevel(request.getProficiencyLevel());
        skill.setDescription(request.getDescription());
        skill.setCategory(request.getCategory());
        skill.setUpdatedAt(LocalDateTime.now());

        skill = skillRepository.save(skill);
        return mapToResponse(skill);
    }

    public void deleteSkill(Long skillId) {
        skillRepository.deleteById(skillId);
    }

    public List<SkillResponse> getStudentSkills(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return skillRepository.findByStudent(student).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public SkillResponse getSkill(Long skillId) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        return mapToResponse(skill);
    }

    private SkillResponse mapToResponse(Skill skill) {
        return SkillResponse.builder()
                .id(skill.getId())
                .skillName(skill.getSkillName())
                .proficiencyLevel(skill.getProficiencyLevel())
                .description(skill.getDescription())
                .category(skill.getCategory())
                .isVerified(skill.getIsVerified())
                .createdAt(skill.getCreatedAt())
                .build();
    }
}
