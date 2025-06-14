package com.skillrec.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfileRequest {
    private String careerGoal;
    private String interests;
    private String educationLevel;
    private Integer yearsOfExperience;
    private String preferredLearningStyle;
    private Integer availabilityHoursPerWeek;
    private String budgetRange;
}
