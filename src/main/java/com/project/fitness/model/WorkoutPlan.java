package com.project.fitness.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "workout_plans")
public class WorkoutPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "FK_USER_WORKOUT_PLAN"))
    @JsonIgnore
    private User user;

    @Column(nullable = false)
    private String fitnessGoal;

    private String planName;

    private Integer durationWeeks;

    private String fitnessLevel;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String planDetails;

    @Column(columnDefinition = "TEXT")
    private String nutritionNotes;

    @Column(columnDefinition = "TEXT")
    private String disclaimer;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
