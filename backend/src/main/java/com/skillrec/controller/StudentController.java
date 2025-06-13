package com.skillrec.controller;

import com.skillrec.dto.StudentProfileRequest;
import com.skillrec.dto.StudentProfileResponse;
import com.skillrec.dto.RecommendationResponse;
import com.skillrec.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/{studentId}/profile")
    public ResponseEntity<StudentProfileResponse> getProfile(@PathVariable Long studentId) {
        try {
            StudentProfileResponse profile = studentService.getProfile(studentId);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            log.error("Error fetching profile: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @PutMapping("/{studentId}/profile")
    public ResponseEntity<StudentProfileResponse> updateProfile(
            @PathVariable Long studentId,
            @RequestBody StudentProfileRequest request) {
        try {
            StudentProfileResponse profile = studentService.updateProfile(studentId, request);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            log.error("Error updating profile: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @GetMapping("/{studentId}/recommendations")
    public ResponseEntity<List<RecommendationResponse>> getRecommendations(@PathVariable Long studentId) {
        try {
            List<RecommendationResponse> recommendations = studentService.getRecommendations(studentId);
            return ResponseEntity.ok(recommendations);
        } catch (Exception e) {
            log.error("Error fetching recommendations: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @PostMapping("/{studentId}/generate-recommendations")
    public ResponseEntity<List<RecommendationResponse>> generateRecommendations(@PathVariable Long studentId) {
        try {
            List<RecommendationResponse> recommendations = studentService.generateRecommendations(studentId);
            return ResponseEntity.status(HttpStatus.CREATED).body(recommendations);
        } catch (Exception e) {
            log.error("Error generating recommendations: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @PatchMapping("/{studentId}/recommendations/{recommendationId}/status")
    public ResponseEntity<RecommendationResponse> updateRecommendationStatus(
            @PathVariable Long studentId,
            @PathVariable Long recommendationId,
            @RequestParam String status) {
        try {
            RecommendationResponse response = studentService.updateRecommendationStatus(recommendationId, status);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error updating recommendation status: {}", e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }
}
