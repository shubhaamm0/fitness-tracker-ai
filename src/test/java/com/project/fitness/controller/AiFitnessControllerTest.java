package com.project.fitness.controller;

import com.project.fitness.dto.*;
import com.project.fitness.service.AiFitnessService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiFitnessControllerTest {

    @Mock
    private AiFitnessService aiFitnessService;

    @InjectMocks
    private AiFitnessController aiFitnessController;

    private Authentication authentication;

    @BeforeEach
    void setUp() {
        authentication = new UsernamePasswordAuthenticationToken("user-123", null, List.of());
    }

    @Test
    void testGetRecommendations() {
        WorkoutRecommendationRequest request = WorkoutRecommendationRequest.builder()
                .fitnessGoal("Weight Loss")
                .build();

        WorkoutRecommendationResponse expected = WorkoutRecommendationResponse.builder()
                .summary("Cardio focus")
                .build();

        when(aiFitnessService.getWorkoutRecommendations("user-123", request)).thenReturn(expected);

        ResponseEntity<WorkoutRecommendationResponse> response = aiFitnessController.getRecommendations(authentication, request);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Cardio focus", response.getBody().getSummary());
    }

    @Test
    void testChat() {
        FitnessChatRequest request = FitnessChatRequest.builder()
                .message("Hello AI")
                .build();

        FitnessChatResponse expected = FitnessChatResponse.builder()
                .response("Hello! How can I help?")
                .timestamp(LocalDateTime.now())
                .build();

        when(aiFitnessService.chatWithAssistant("user-123", request)).thenReturn(expected);

        ResponseEntity<FitnessChatResponse> response = aiFitnessController.chat(authentication, request);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Hello! How can I help?", response.getBody().getResponse());
    }

    @Test
    void testAnalyzeActivities() {
        ActivityAnalysisResponse expected = ActivityAnalysisResponse.builder()
                .totalWorkouts(5)
                .weeklySummary("Great job this week!")
                .build();

        when(aiFitnessService.analyzeActivities("user-123")).thenReturn(expected);

        ResponseEntity<ActivityAnalysisResponse> response = aiFitnessController.analyzeActivities(authentication);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(5, response.getBody().getTotalWorkouts());
    }
}
