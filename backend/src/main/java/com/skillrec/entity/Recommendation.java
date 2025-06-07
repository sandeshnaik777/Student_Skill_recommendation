package com.skillrec.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "recommendations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private String recommendationType; // Course, LearningPath, Project, Role

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String resourceUrl;

    @Column(name = "difficulty_level")
    private String difficultyLevel; // Beginner, Intermediate, Advanced

    @Column(name = "estimated_hours")
    private Integer estimatedHours;

    @Column(name = "confidence_score")
    private Double confidenceScore; // 0-100

    @Column(name = "priority_score")
    private Double priorityScore; // 0-100

    @Column(columnDefinition = "TEXT")
    private String reasoning; // Why this recommendation was made

    @Column(name = "status")
    private String status = "PENDING"; // PENDING, ACCEPTED, REJECTED, COMPLETED

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
