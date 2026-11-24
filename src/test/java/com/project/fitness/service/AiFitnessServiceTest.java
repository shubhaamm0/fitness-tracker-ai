package com.project.fitness.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.fitness.dto.*;
import com.project.fitness.model.*;
import com.project.fitness.repository.ActivityRepository;
import com.project.fitness.repository.FitnessChatHistoryRepository;
import com.project.fitness.repository.UserRepository;
import com.project.fitness.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiFitnessServiceTest {

    @Mock
    private GeminiAiService geminiAiService;

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FitnessChatHistoryRepository chatHistoryRepository;

    @Mock
    private WorkoutPlanRepository workoutPlanRepository;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private AiFitnessService aiFitnessService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id("user-123")
                .email("test@example.com")
                .firstName("Test")
                .lastName("User")
                .role(UserRole.USER)
                .build();
    }

    @Test
    void testGetWorkoutRecommendations_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(activityRepository.findByUserId("user-123")).thenReturn(List.of());

        String jsonResponse = "{\n" +
                "  \"summary\": \"Focus on progressive overload\",\n" +
                "  \"recommendedWorkouts\": [\"Push ups: 3x12\", \"Squats: 4x10\"],\n" +
                "  \"weeklySchedule\": [\"Monday: Upper\", \"Wednesday: Lower\"],\n" +
                "  \"recoveryTips\": [\"Sleep 8 hours\"],\n" +
                "  \"safetyGuidelines\": [\"Warm up dynamically\"]\n" +
                "}";

        when(geminiAiService.generateResponse(anyString(), anyString())).thenReturn(jsonResponse);

        WorkoutRecommendationRequest request = WorkoutRecommendationRequest.builder()
                .fitnessGoal("Strength")
                .fitnessLevel("Intermediate")
                .targetDaysPerWeek(4)
                .build();

        WorkoutRecommendationResponse response = aiFitnessService.getWorkoutRecommendations("user-123", request);

        assertNotNull(response);
        assertEquals("Focus on progressive overload", response.getSummary());
        assertEquals(2, response.getRecommendedWorkouts().size());
        assertNotNull(response.getDisclaimer());
    }

    @Test
    void testChatWithAssistant_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(activityRepository.findByUserId("user-123")).thenReturn(List.of());
        when(chatHistoryRepository.findTop20ByUserIdOrderByCreatedAtDesc("user-123")).thenReturn(List.of());
        when(geminiAiService.generateConversationResponse(anyString(), anyList(), anyString()))
                .thenReturn("Drink plenty of water and prioritize protein intake.");

        FitnessChatRequest request = FitnessChatRequest.builder()
                .message("How can I recover faster?")
                .build();

        FitnessChatResponse response = aiFitnessService.chatWithAssistant("user-123", request);

        assertNotNull(response);
        assertEquals("Drink plenty of water and prioritize protein intake.", response.getResponse());
        verify(chatHistoryRepository, times(1)).save(any(FitnessChatHistory.class));
    }

    @Test
    void testAnalyzeActivities_EmptyActivities() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(activityRepository.findByUserId("user-123")).thenReturn(List.of());

        ActivityAnalysisResponse response = aiFitnessService.analyzeActivities("user-123");

        assertNotNull(response);
        assertEquals(0, response.getTotalWorkouts());
        assertTrue(response.getWeeklySummary().contains("No workouts recorded yet"));
        verifyNoInteractions(geminiAiService);
    }

    @Test
    void testAnalyzeActivities_WithActivities() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));

        Activity a1 = Activity.builder()
                .id("act-1")
                .user(testUser)
                .type(ActivityType.RUNNING)
                .duration(30)
                .caloriesBurned(300)
                .startTime(LocalDateTime.now())
                .build();

        when(activityRepository.findByUserId("user-123")).thenReturn(List.of(a1));

        String jsonResponse = "{\n" +
                "  \"weeklySummary\": \"Solid running session completed.\",\n" +
                "  \"consistencyTrend\": \"Consistent\",\n" +
                "  \"realisticImprovements\": [\"Add cross training\"],\n" +
                "  \"motivationalInsight\": \"Keep running strong!\"\n" +
                "}";

        when(geminiAiService.generateResponse(anyString(), anyString())).thenReturn(jsonResponse);

        ActivityAnalysisResponse response = aiFitnessService.analyzeActivities("user-123");

        assertNotNull(response);
        assertEquals(1, response.getTotalWorkouts());
        assertEquals(30, response.getTotalDurationMinutes());
        assertEquals(300, response.getTotalCaloriesBurned());
        assertEquals("Solid running session completed.", response.getWeeklySummary());
    }

    @Test
    void testGenerateWorkoutPlan_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(activityRepository.findByUserId("user-123")).thenReturn(List.of());

        String jsonResponse = "{\n" +
                "  \"planName\": \"Hypertrophy 4-Week Plan\",\n" +
                "  \"planDetails\": \"Day 1: Chest & Triceps... Day 2: Back...\",\n" +
                "  \"nutritionNotes\": \"High protein intake\"\n" +
                "}";

        when(geminiAiService.generateResponse(anyString(), anyString())).thenReturn(jsonResponse);

        WorkoutPlan savedPlan = WorkoutPlan.builder()
                .id("plan-1")
                .user(testUser)
                .fitnessGoal("Muscle Gain")
                .planName("Hypertrophy 4-Week Plan")
                .durationWeeks(4)
                .fitnessLevel("Intermediate")
                .planDetails("Day 1: Chest & Triceps... Day 2: Back...")
                .nutritionNotes("High protein intake")
                .disclaimer("General guidance")
                .createdAt(LocalDateTime.now())
                .build();

        when(workoutPlanRepository.save(any(WorkoutPlan.class))).thenReturn(savedPlan);

        WorkoutPlanRequest request = WorkoutPlanRequest.builder()
                .fitnessGoal("Muscle Gain")
                .fitnessLevel("Intermediate")
                .durationWeeks(4)
                .workoutDaysPerWeek(4)
                .build();

        WorkoutPlanResponse response = aiFitnessService.generateWorkoutPlan("user-123", request);

        assertNotNull(response);
        assertEquals("plan-1", response.getId());
        assertEquals("Hypertrophy 4-Week Plan", response.getPlanName());
    }

    @Test
    void testGetNutritionSuggestions_Success() {
        when(userRepository.findById("user-123")).thenReturn(Optional.of(testUser));
        when(activityRepository.findByUserId("user-123")).thenReturn(List.of());

        String jsonResponse = "{\n" +
                "  \"generalGuidance\": \"Maintain a slight caloric deficit.\",\n" +
                "  \"mealSuggestions\": [\"Oatmeal with berries\", \"Grilled chicken salad\"],\n" +
                "  \"prePostWorkoutSnacks\": [\"Banana before\", \"Protein shake after\"],\n" +
                "  \"hydrationTips\": [\"Drink 3 liters daily\"]\n" +
                "}";

        when(geminiAiService.generateResponse(anyString(), anyString())).thenReturn(jsonResponse);

        NutritionAdviceRequest request = NutritionAdviceRequest.builder()
                .fitnessGoal("Fat Loss")
                .dietaryPreference("High-Protein")
                .build();

        NutritionAdviceResponse response = aiFitnessService.getNutritionSuggestions("user-123", request);

        assertNotNull(response);
        assertEquals("Fat Loss", response.getGoal());
        assertEquals(2, response.getMealSuggestions().size());
        assertNotNull(response.getMedicalDisclaimer());
    }
}
