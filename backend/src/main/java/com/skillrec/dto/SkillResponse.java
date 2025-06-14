package com.skillrec.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillResponse {
    private Long id;
    private String skillName;
    private Integer proficiencyLevel;
    private String description;
    private String category;
    private Boolean isVerified;
    private LocalDateTime createdAt;
}
