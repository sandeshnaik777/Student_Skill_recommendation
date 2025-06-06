package com.skillrec.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String careerGoal;

    @Column(columnDefinition = "TEXT")
    private String interests;

    @Column(name = "education_level")
    private String educationLevel; // High School, Bachelor, Master

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience = 0;

    @Column(name = "preferred_learning_style")
    private String preferredLearningStyle; // Video, Reading, Hands-on, Mixed

    @Column(name = "availability_hours_per_week")
    private Integer availabilityHoursPerWeek = 10;

    @Column(name = "budget_range")
    private String budgetRange; // Free, Low, Medium, High

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Skill> skills = new HashSet<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Recommendation> recommendations = new HashSet<>();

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
