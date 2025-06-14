package com.skillrec.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationResponse {
    private Long id;
    private String recommendationType;
    private String title;
    private String description;
    private String resourceUrl;
    private String difficultyLevel;
    private Integer estimatedHours;
    private Double confidenceScore;
    private Double priorityScore;
    private String reasoning;
    private String status;
    private LocalDateTime createdAt;
}
