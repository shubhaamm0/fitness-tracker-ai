package com.project.fitness.repository;

import com.project.fitness.model.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, String> {

    List<WorkoutPlan> findByUserIdOrderByCreatedAtDesc(String userId);

    Optional<WorkoutPlan> findFirstByUserIdOrderByCreatedAtDesc(String userId);
}
