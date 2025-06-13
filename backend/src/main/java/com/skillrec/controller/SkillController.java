package com.skillrec.controller;

import com.skillrec.dto.SkillRequest;
import com.skillrec.dto.SkillResponse;
import com.skillrec.service.SkillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/skills")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class SkillController {

    private final SkillService skillService;

    @PostMapping("/student/{studentId}")
    public ResponseEntity<SkillResponse> addSkill(
            @PathVariable Long studentId,
            @RequestBody SkillRequest request) {
        try {
            SkillResponse response = skillService.addSkill(studentId, request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error adding skill: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<SkillResponse>> getStudentSkills(@PathVariable Long studentId) {
        try {
            List<SkillResponse> skills = skillService.getStudentSkills(studentId);
            return ResponseEntity.ok(skills);
        } catch (Exception e) {
            log.error("Error fetching skills: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @GetMapping("/{skillId}")
    public ResponseEntity<SkillResponse> getSkill(@PathVariable Long skillId) {
        try {
            SkillResponse skill = skillService.getSkill(skillId);
            return ResponseEntity.ok(skill);
        } catch (Exception e) {
            log.error("Error fetching skill: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @PutMapping("/{skillId}")
    public ResponseEntity<SkillResponse> updateSkill(
            @PathVariable Long skillId,
            @RequestBody SkillRequest request) {
        try {
            SkillResponse response = skillService.updateSkill(skillId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error updating skill: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @DeleteMapping("/{skillId}")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long skillId) {
        try {
            skillService.deleteSkill(skillId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting skill: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }
}
