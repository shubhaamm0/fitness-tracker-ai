package com.project.fitness.service;

import com.project.fitness.dto.WorkoutPlanRequest;
import com.project.fitness.dto.WorkoutPlanResponse;
import com.project.fitness.model.User;
import com.project.fitness.model.WorkoutPlan;
import com.project.fitness.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkoutServiceTest {

    @Mock
    private AiFitnessService aiFitnessService;

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    @InjectMocks
    private WorkoutService workoutService;

    @Test
    void testGeneratePlan() {
        WorkoutPlanRequest req = WorkoutPlanRequest.builder().fitnessGoal("Endurance").build();
        WorkoutPlanResponse res = WorkoutPlanResponse.builder().id("p-1").planName("Endurance Plan").build();

        when(aiFitnessService.generateWorkoutPlan("user-1", req)).thenReturn(res);

        WorkoutPlanResponse actual = workoutService.generatePlan("user-1", req);
        assertEquals("p-1", actual.getId());
        assertEquals("Endurance Plan", actual.getPlanName());
    }

    @Test
    void testGetPlanById_Success() {
        User user = User.builder().id("user-1").build();
        WorkoutPlan plan = WorkoutPlan.builder()
                .id("p-1")
                .user(user)
                .planName("Test Plan")
                .fitnessGoal("Strength")
                .planDetails("Details")
                .createdAt(LocalDateTime.now())
                .build();

        when(workoutPlanRepository.findById("p-1")).thenReturn(Optional.of(plan));

        WorkoutPlanResponse response = workoutService.getPlanById("user-1", "p-1");
        assertNotNull(response);
        assertEquals("Test Plan", response.getPlanName());
    }

    @Test
    void testGetPlanById_Unauthorized() {
        User otherUser = User.builder().id("other-user").build();
        WorkoutPlan plan = WorkoutPlan.builder()
                .id("p-1")
                .user(otherUser)
                .build();

        when(workoutPlanRepository.findById("p-1")).thenReturn(Optional.of(plan));

        assertThrows(RuntimeException.class, () -> workoutService.getPlanById("user-1", "p-1"));
    }
}
