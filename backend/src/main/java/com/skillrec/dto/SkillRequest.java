package com.skillrec.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillRequest {
    private String skillName;
    private Integer proficiencyLevel; // 1-5
    private String description;
    private String category;
}
