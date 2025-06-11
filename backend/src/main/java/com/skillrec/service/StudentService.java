package com.skillrec.service;

import com.skillrec.dto.StudentProfileRequest;
import com.skillrec.dto.StudentProfileResponse;
import com.skillrec.dto.SkillResponse;
import com.skillrec.dto.RecommendationResponse;
import com.skillrec.entity.Student;
import com.skillrec.entity.Recommendation;
import com.skillrec.repository.StudentRepository;
import com.skillrec.repository.RecommendationRepository;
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
public class StudentService {

    private final StudentRepository studentRepository;
    private final RecommendationRepository recommendationRepository;
    private final RecommendationEngine recommendationEngine;

    public StudentProfileResponse getProfile(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return mapToResponse(student);
    }

    public StudentProfileResponse updateProfile(Long studentId, StudentProfileRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        student.setCareerGoal(request.getCareerGoal());
        student.setInterests(request.getInterests());
        student.setEducationLevel(request.getEducationLevel());
        student.setYearsOfExperience(request.getYearsOfExperience());
        student.setPreferredLearningStyle(request.getPreferredLearningStyle());
        student.setAvailabilityHoursPerWeek(request.getAvailabilityHoursPerWeek());
        student.setBudgetRange(request.getBudgetRange());
        student.setUpdatedAt(LocalDateTime.now());

        student = studentRepository.save(student);
        return mapToResponse(student);
    }

    public List<RecommendationResponse> getRecommendations(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return recommendationRepository.findByStudent(student).stream()
                .sorted((a, b) -> Double.compare(b.getPriorityScore(), a.getPriorityScore()))
                .map(this::mapRecommendationToResponse)
                .collect(Collectors.toList());
    }

    public List<RecommendationResponse> generateRecommendations(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Clear old pending recommendations
        List<Recommendation> oldRecs = recommendationRepository.findByStudentAndStatus(student, "PENDING");
        recommendationRepository.deleteAll(oldRecs);

        // Generate new recommendations
        List<Recommendation> recommendations = recommendationEngine.generateRecommendations(student);
        recommendations = recommendationRepository.saveAll(recommendations);

        return recommendations.stream()
                .map(this::mapRecommendationToResponse)
                .collect(Collectors.toList());
    }

    public RecommendationResponse updateRecommendationStatus(Long recommendationId, String status) {
        Recommendation recommendation = recommendationRepository.findById(recommendationId)
                .orElseThrow(() -> new RuntimeException("Recommendation not found"));

        recommendation.setStatus(status);
        recommendation.setUpdatedAt(LocalDateTime.now());

        recommendation = recommendationRepository.save(recommendation);
        return mapRecommendationToResponse(recommendation);
    }

    private StudentProfileResponse mapToResponse(Student student) {
        return StudentProfileResponse.builder()
                .id(student.getId())
                .careerGoal(student.getCareerGoal())
                .interests(student.getInterests())
                .educationLevel(student.getEducationLevel())
                .yearsOfExperience(student.getYearsOfExperience())
                .preferredLearningStyle(student.getPreferredLearningStyle())
                .availabilityHoursPerWeek(student.getAvailabilityHoursPerWeek())
                .budgetRange(student.getBudgetRange())
                .skills(student.getSkills().stream()
                        .map(s -> SkillResponse.builder()
                                .id(s.getId())
                                .skillName(s.getSkillName())
                                .proficiencyLevel(s.getProficiencyLevel())
                                .description(s.getDescription())
                                .category(s.getCategory())
                                .isVerified(s.getIsVerified())
                                .createdAt(s.getCreatedAt())
                                .build())
                        .collect(Collectors.toSet()))
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }

    private RecommendationResponse mapRecommendationToResponse(Recommendation rec) {
        return RecommendationResponse.builder()
                .id(rec.getId())
                .recommendationType(rec.getRecommendationType())
                .title(rec.getTitle())
                .description(rec.getDescription())
                .resourceUrl(rec.getResourceUrl())
                .difficultyLevel(rec.getDifficultyLevel())
                .estimatedHours(rec.getEstimatedHours())
                .confidenceScore(rec.getConfidenceScore())
                .priorityScore(rec.getPriorityScore())
                .reasoning(rec.getReasoning())
                .status(rec.getStatus())
                .createdAt(rec.getCreatedAt())
                .build();
    }
}
