package com.project.fitness.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.fitness.dto.*;
import com.project.fitness.exceptions.AiServiceException;
import com.project.fitness.model.Activity;
import com.project.fitness.model.FitnessChatHistory;
import com.project.fitness.model.User;
import com.project.fitness.model.WorkoutPlan;
import com.project.fitness.repository.ActivityRepository;
import com.project.fitness.repository.FitnessChatHistoryRepository;
import com.project.fitness.repository.UserRepository;
import com.project.fitness.repository.WorkoutPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiFitnessService {

    private final GeminiAiService geminiAiService;
    private final ActivityRepository activityRepository;
    private final UserRepository userRepository;
    private final FitnessChatHistoryRepository chatHistoryRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final ObjectMapper objectMapper;

    private static final String MEDICAL_DISCLAIMER =
            "Disclaimer: These recommendations and plans are general wellness and fitness suggestions, not medical advice. " +
            "Always consult a physician or healthcare provider before starting any new exercise or nutrition regimen.";

    /**
     * A. Personalized Workout Recommendations
     */
    public WorkoutRecommendationResponse getWorkoutRecommendations(String userId, WorkoutRecommendationRequest request) {
        User user = getUser(userId);
        List<Activity> activities = activityRepository.findByUserId(userId);

        String activityContext = buildActivitySummaryContext(activities);

        String systemPrompt = "You are an elite certified personal trainer and fitness consultant. " +
                "Provide personalized, safe, and motivating workout recommendations based on the user's goals, fitness level, and activity history. " +
                "Respond in valid JSON format with the following keys:\n" +
                "{\n" +
                "  \"summary\": \"Concise overview of recommended strategy\",\n" +
                "  \"recommendedWorkouts\": [\"Workout 1 description with sets/reps/duration\", \"Workout 2...\"],\n" +
                "  \"weeklySchedule\": [\"Monday: ...\", \"Wednesday: ...\", \"Friday: ...\"],\n" +
                "  \"recoveryTips\": [\"Hydration tip\", \"Sleep tip\", \"Active recovery tip\"],\n" +
                "  \"safetyGuidelines\": [\"Warm-up guideline\", \"Form tip\", \"Injury prevention tip\"]\n" +
                "}\n" +
                "Do not include Markdown backticks around the JSON. Only return pure valid JSON.";

        String userPrompt = String.format(
                "User Name: %s %s\n" +
                "Fitness Goal: %s\n" +
                "Fitness Level: %s\n" +
                "Target Days Per Week: %s\n" +
                "Preferred Activity Type: %s\n" +
                "Additional Notes: %s\n\n" +
                "User's Activity History:\n%s\n\n" +
                "Generate custom, progressive workout recommendations.",
                user.getFirstName(), user.getLastName(),
                request.getFitnessGoal(),
                request.getFitnessLevel() != null ? request.getFitnessLevel() : "Intermediate",
                request.getTargetDaysPerWeek() != null ? request.getTargetDaysPerWeek() : 4,
                request.getPreferredActivityType() != null ? request.getPreferredActivityType() : "General",
                request.getAdditionalNotes() != null ? request.getAdditionalNotes() : "None",
                activityContext
        );

        String aiResponse = geminiAiService.generateResponse(systemPrompt, userPrompt);
        return parseRecommendationResponse(aiResponse);
    }

    /**
     * B. AI Fitness Assistant Chatbot
     */
    @Transactional
    public FitnessChatResponse chatWithAssistant(String userId, FitnessChatRequest request) {
        User user = getUser(userId);
        List<Activity> recentActivities = activityRepository.findByUserId(userId);
        List<FitnessChatHistory> history = chatHistoryRepository.findTop20ByUserIdOrderByCreatedAtDesc(userId);
        Collections.reverse(history);

        String activityContext = buildActivitySummaryContext(recentActivities);

        String systemPrompt = "You are 'FitPulse AI', an encouraging, knowledgeable, and empathetic AI fitness coach. " +
                "You answer questions regarding exercise techniques, workout planning, muscle recovery, consistency habits, and nutrition. " +
                "Always be motivating, actionable, and safety-conscious. " +
                "Remember that your answers are general wellness guidance and never clinical or medical advice. " +
                "Here is the user's profile and logged fitness activity background:\n" +
                "Name: " + user.getFirstName() + " " + user.getLastName() + "\n" +
                "Logged Activity Context:\n" + activityContext + "\n" +
                "Use this activity context naturally when relevant to tailor your advice.";

        List<Message> historyMessages = new ArrayList<>();
        for (FitnessChatHistory item : history) {
            historyMessages.add(new UserMessage(item.getUserMessage()));
            historyMessages.add(new AssistantMessage(item.getAiResponse()));
        }

        String aiResponseText = geminiAiService.generateConversationResponse(systemPrompt, historyMessages, request.getMessage());

        FitnessChatHistory chatEntity = FitnessChatHistory.builder()
                .user(user)
                .userMessage(request.getMessage())
                .aiResponse(aiResponseText)
                .build();
        chatHistoryRepository.save(chatEntity);

        List<String> suggestedQuestions = List.of(
                "How can I optimize my recovery between workouts?",
                "What is a good progressive overload plan for my goals?",
                "How do I prevent burnout while staying consistent?"
        );

        return FitnessChatResponse.builder()
                .response(aiResponseText)
                .timestamp(LocalDateTime.now())
                .suggestedQuestions(suggestedQuestions)
                .build();
    }

    public List<FitnessChatHistory> getChatHistory(String userId) {
        return chatHistoryRepository.findByUserIdOrderByCreatedAtAsc(userId);
    }

    @Transactional
    public void clearChatHistory(String userId) {
        chatHistoryRepository.deleteByUserId(userId);
    }

    /**
     * C. AI Activity Analysis
     */
    public ActivityAnalysisResponse analyzeActivities(String userId) {
        User user = getUser(userId);
        List<Activity> activities = activityRepository.findByUserId(userId);

        int totalWorkouts = activities.size();
        int totalDuration = activities.stream().mapToInt(a -> a.getDuration() != null ? a.getDuration() : 0).sum();
        int totalCalories = activities.stream().mapToInt(a -> a.getCaloriesBurned() != null ? a.getCaloriesBurned() : 0).sum();
        double avgDuration = totalWorkouts > 0 ? (double) totalDuration / totalWorkouts : 0.0;

        Map<String, Integer> workoutsByType = new HashMap<>();
        for (Activity a : activities) {
            String typeName = a.getType() != null ? a.getType().name() : "OTHER";
            workoutsByType.put(typeName, workoutsByType.getOrDefault(typeName, 0) + 1);
        }

        if (totalWorkouts == 0) {
            return ActivityAnalysisResponse.builder()
                    .totalWorkouts(0)
                    .totalDurationMinutes(0)
                    .totalCaloriesBurned(0)
                    .averageDurationMinutes(0.0)
                    .workoutsByType(Collections.emptyMap())
                    .weeklySummary("No workouts recorded yet. Start logging your activities to receive AI-powered analysis!")
                    .consistencyTrend("Getting Started - Log your first workout this week.")
                    .realisticImprovements(List.of(
                            "Log your first 20-30 minute session to establish a baseline.",
                            "Focus on consistency over intensity for your first 2 weeks.",
                            "Set a reminder for workout days."
                    ))
                    .motivationalInsight("Every journey begins with a single step. Let's start tracking today!")
                    .build();
        }

        String systemPrompt = "You are an analytical fitness data scientist and athletic coach. " +
                "Analyze the user's recorded workouts and return a structured JSON response with:\n" +
                "{\n" +
                "  \"weeklySummary\": \"A clear, 2-3 sentence overview of the user's training volume and achievements\",\n" +
                "  \"consistencyTrend\": \"Assessment of consistency (e.g. Highly Consistent, Building Momentum, or Irregular)\",\n" +
                "  \"realisticImprovements\": [\"Concrete tip 1\", \"Concrete tip 2\", \"Concrete tip 3\"],\n" +
                "  \"motivationalInsight\": \"An uplifting, data-driven encouraging note\"\n" +
                "}\n" +
                "Return only valid JSON without Markdown fences.";

        String userPrompt = String.format(
                "User: %s %s\n" +
                "Total Workouts: %d\n" +
                "Total Active Minutes: %d\n" +
                "Total Calories Burned: %d\n" +
                "Average Duration: %.1f minutes\n" +
                "Workouts by Category: %s\n\n" +
                "Recent Activity Logs:\n%s\n\n" +
                "Analyze these fitness metrics.",
                user.getFirstName(), user.getLastName(),
                totalWorkouts, totalDuration, totalCalories, avgDuration,
                workoutsByType.toString(),
                buildActivitySummaryContext(activities)
        );

        String aiResponse = geminiAiService.generateResponse(systemPrompt, userPrompt);
        return parseActivityAnalysisResponse(aiResponse, totalWorkouts, totalDuration, totalCalories, avgDuration, workoutsByType);
    }

    /**
     * D. AI Fitness Plan Generator
     */
    @Transactional
    public WorkoutPlanResponse generateWorkoutPlan(String userId, WorkoutPlanRequest request) {
        User user = getUser(userId);
        List<Activity> activities = activityRepository.findByUserId(userId);
        String activityContext = buildActivitySummaryContext(activities);

        int durationWeeks = request.getDurationWeeks() != null ? request.getDurationWeeks() : 4;
        int daysPerWeek = request.getWorkoutDaysPerWeek() != null ? request.getWorkoutDaysPerWeek() : 4;
        String level = request.getFitnessLevel() != null ? request.getFitnessLevel() : "Intermediate";

        String systemPrompt = "You are an elite strength and conditioning specialist. " +
                "Create a comprehensive, structured weekly workout plan including exercises, sets, reps, duration, and designated rest days. " +
                "Also provide general nutrition notes to support the plan. " +
                "Return valid JSON with keys:\n" +
                "{\n" +
                "  \"planName\": \"Descriptive title of the plan\",\n" +
                "  \"planDetails\": \"Structured day-by-day weekly breakdown in readable markdown\",\n" +
                "  \"nutritionNotes\": \"Practical nutrition and hydration guidance for this plan\"\n" +
                "}\n" +
                "Return only valid JSON without backticks.";

        String userPrompt = String.format(
                "User Name: %s\n" +
                "Goal: %s\n" +
                "Fitness Level: %s\n" +
                "Duration: %d weeks\n" +
                "Workout Days Per Week: %d\n" +
                "Focus Area: %s\n\n" +
                "Recent Activities:\n%s\n\n" +
                "Generate the weekly plan.",
                user.getFirstName(), request.getFitnessGoal(), level, durationWeeks, daysPerWeek,
                request.getFocusArea() != null ? request.getFocusArea() : "Full Body",
                activityContext
        );

        String aiResponse = geminiAiService.generateResponse(systemPrompt, userPrompt);

        String planName = "Custom " + request.getFitnessGoal() + " Plan";
        String planDetails = aiResponse;
        String nutritionNotes = "Focus on lean proteins, complex carbs, and staying well hydrated.";

        try {
            JsonNode root = parseJsonNode(aiResponse);
            if (root.has("planName")) planName = root.get("planName").asText();
            if (root.has("planDetails")) planDetails = root.get("planDetails").asText();
            if (root.has("nutritionNotes")) nutritionNotes = root.get("nutritionNotes").asText();
        } catch (Exception e) {
            log.warn("Could not parse JSON for workout plan, using raw response: {}", e.getMessage());
        }

        WorkoutPlan plan = WorkoutPlan.builder()
                .user(user)
                .fitnessGoal(request.getFitnessGoal())
                .planName(planName)
                .durationWeeks(durationWeeks)
                .fitnessLevel(level)
                .planDetails(planDetails)
                .nutritionNotes(nutritionNotes)
                .disclaimer(MEDICAL_DISCLAIMER)
                .build();

        WorkoutPlan saved = workoutPlanRepository.save(plan);

        return WorkoutPlanResponse.builder()
                .id(saved.getId())
                .fitnessGoal(saved.getFitnessGoal())
                .planName(saved.getPlanName())
                .durationWeeks(saved.getDurationWeeks())
                .fitnessLevel(saved.getFitnessLevel())
                .planDetails(saved.getPlanDetails())
                .nutritionNotes(saved.getNutritionNotes())
                .disclaimer(saved.getDisclaimer())
                .createdAt(saved.getCreatedAt())
                .build();
    }

    public List<WorkoutPlanResponse> getUserWorkoutPlans(String userId) {
        return workoutPlanRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(plan -> WorkoutPlanResponse.builder()
                        .id(plan.getId())
                        .fitnessGoal(plan.getFitnessGoal())
                        .planName(plan.getPlanName())
                        .durationWeeks(plan.getDurationWeeks())
                        .fitnessLevel(plan.getFitnessLevel())
                        .planDetails(plan.getPlanDetails())
                        .nutritionNotes(plan.getNutritionNotes())
                        .disclaimer(plan.getDisclaimer())
                        .createdAt(plan.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * E. AI Nutrition Suggestions
     */
    public NutritionAdviceResponse getNutritionSuggestions(String userId, NutritionAdviceRequest request) {
        User user = getUser(userId);
        List<Activity> activities = activityRepository.findByUserId(userId);
        String activityContext = buildActivitySummaryContext(activities);

        String systemPrompt = "You are a sports nutritionist providing evidence-based, general healthy eating advice. " +
                "You DO NOT diagnose medical conditions or prescribe diets for medical conditions. " +
                "Return valid JSON with keys:\n" +
                "{\n" +
                "  \"generalGuidance\": \"Overview of nutritional strategy for this goal\",\n" +
                "  \"mealSuggestions\": [\"Breakfast idea\", \"Lunch idea\", \"Dinner idea\"],\n" +
                "  \"prePostWorkoutSnacks\": [\"Pre-workout snack\", \"Post-workout recovery snack\"],\n" +
                "  \"hydrationTips\": [\"Hydration tip 1\", \"Hydration tip 2\"]\n" +
                "}\n" +
                "Return only valid JSON without backticks.";

        String userPrompt = String.format(
                "User: %s\n" +
                "Fitness Goal: %s\n" +
                "Dietary Preference: %s\n" +
                "Target Calories: %s\n\n" +
                "Recent Physical Activity Context:\n%s\n\n" +
                "Provide healthy eating suggestions.",
                user.getFirstName(), request.getFitnessGoal(),
                request.getDietaryPreference() != null ? request.getDietaryPreference() : "None",
                request.getTargetCalories() != null ? request.getTargetCalories().toString() : "Not specified",
                activityContext
        );

        String aiResponse = geminiAiService.generateResponse(systemPrompt, userPrompt);
        return parseNutritionResponse(aiResponse, request.getFitnessGoal());
    }

    // Helper methods
    private User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
    }

    private String buildActivitySummaryContext(List<Activity> activities) {
        if (activities == null || activities.isEmpty()) {
            return "No previous workouts logged.";
        }
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(activities.size(), 10);
        for (int i = 0; i < limit; i++) {
            Activity a = activities.get(i);
            sb.append(String.format("- %s: %d mins, %s calories burned (Date: %s)\n",
                    a.getType(),
                    a.getDuration() != null ? a.getDuration() : 0,
                    a.getCaloriesBurned() != null ? a.getCaloriesBurned().toString() : "N/A",
                    a.getStartTime() != null ? a.getStartTime().toLocalDate().toString() : "Recent"));
        }
        return sb.toString();
    }

    private JsonNode parseJsonNode(String raw) {
        String clean = raw.trim();
        if (clean.startsWith("```json")) clean = clean.substring(7);
        if (clean.startsWith("```")) clean = clean.substring(3);
        if (clean.endsWith("```")) clean = clean.substring(0, clean.length() - 3);
        clean = clean.trim();
        try {
            return objectMapper.readTree(clean);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse JSON: " + e.getMessage(), e);
        }
    }

    private WorkoutRecommendationResponse parseRecommendationResponse(String raw) {
        try {
            JsonNode root = parseJsonNode(raw);
            return WorkoutRecommendationResponse.builder()
                    .summary(root.has("summary") ? root.get("summary").asText() : "Custom workout recommendation")
                    .recommendedWorkouts(toList(root.get("recommendedWorkouts")))
                    .weeklySchedule(toList(root.get("weeklySchedule")))
                    .recoveryTips(toList(root.get("recoveryTips")))
                    .safetyGuidelines(toList(root.get("safetyGuidelines")))
                    .disclaimer(MEDICAL_DISCLAIMER)
                    .build();
        } catch (Exception e) {
            log.warn("Could not parse JSON recommendation, returning structured fallback from text: {}", e.getMessage());
            return WorkoutRecommendationResponse.builder()
                    .summary(raw)
                    .recommendedWorkouts(List.of("Perform exercises tailored to your goal with progressive overload."))
                    .weeklySchedule(List.of("3 to 5 sessions per week with adequate rest days."))
                    .recoveryTips(List.of("Ensure 7-8 hours of sleep and adequate hydration."))
                    .safetyGuidelines(List.of("Warm up dynamically before starting and stop if you experience sharp pain."))
                    .disclaimer(MEDICAL_DISCLAIMER)
                    .build();
        }
    }

    private ActivityAnalysisResponse parseActivityAnalysisResponse(String raw, int totalWorkouts, int totalDuration,
                                                                   int totalCalories, double avgDuration,
                                                                   Map<String, Integer> workoutsByType) {
        try {
            JsonNode root = parseJsonNode(raw);
            return ActivityAnalysisResponse.builder()
                    .totalWorkouts(totalWorkouts)
                    .totalDurationMinutes(totalDuration)
                    .totalCaloriesBurned(totalCalories)
                    .averageDurationMinutes(avgDuration)
                    .workoutsByType(workoutsByType)
                    .weeklySummary(root.has("weeklySummary") ? root.get("weeklySummary").asText() : "Weekly summary generated.")
                    .consistencyTrend(root.has("consistencyTrend") ? root.get("consistencyTrend").asText() : "Consistent")
                    .realisticImprovements(toList(root.get("realisticImprovements")))
                    .motivationalInsight(root.has("motivationalInsight") ? root.get("motivationalInsight").asText() : "Keep moving forward!")
                    .build();
        } catch (Exception e) {
            return ActivityAnalysisResponse.builder()
                    .totalWorkouts(totalWorkouts)
                    .totalDurationMinutes(totalDuration)
                    .totalCaloriesBurned(totalCalories)
                    .averageDurationMinutes(avgDuration)
                    .workoutsByType(workoutsByType)
                    .weeklySummary(raw)
                    .consistencyTrend("Steady progress observed.")
                    .realisticImprovements(List.of("Increase weekly volume by 10% gradually.", "Incorporate stretching post-workout."))
                    .motivationalInsight("Consistency is the key to lasting fitness.")
                    .build();
        }
    }

    private NutritionAdviceResponse parseNutritionResponse(String raw, String goal) {
        try {
            JsonNode root = parseJsonNode(raw);
            return NutritionAdviceResponse.builder()
                    .goal(goal)
                    .generalGuidance(root.has("generalGuidance") ? root.get("generalGuidance").asText() : "Balanced nutrition guidance.")
                    .mealSuggestions(toList(root.get("mealSuggestions")))
                    .prePostWorkoutSnacks(toList(root.get("prePostWorkoutSnacks")))
                    .hydrationTips(toList(root.get("hydrationTips")))
                    .medicalDisclaimer(MEDICAL_DISCLAIMER)
                    .build();
        } catch (Exception e) {
            return NutritionAdviceResponse.builder()
                    .goal(goal)
                    .generalGuidance(raw)
                    .mealSuggestions(List.of("Focus on whole grains, lean proteins, vegetables, and healthy fats."))
                    .prePostWorkoutSnacks(List.of("Pre-workout: Banana or oats", "Post-workout: Whey protein or Greek yogurt"))
                    .hydrationTips(List.of("Drink 2.5 to 3.5 liters of water daily."))
                    .medicalDisclaimer(MEDICAL_DISCLAIMER)
                    .build();
        }
    }

    private List<String> toList(JsonNode node) {
        List<String> list = new ArrayList<>();
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                list.add(item.asText());
            }
        }
        return list;
    }
}
