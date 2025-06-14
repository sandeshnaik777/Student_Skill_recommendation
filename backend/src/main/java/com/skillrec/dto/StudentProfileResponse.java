package com.skillrec.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfileResponse {
    private Long id;
    private String careerGoal;
    private String interests;
    private String educationLevel;
    private Integer yearsOfExperience;
    private String preferredLearningStyle;
    private Integer availabilityHoursPerWeek;
    private String budgetRange;
    private Set<SkillResponse> skills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
