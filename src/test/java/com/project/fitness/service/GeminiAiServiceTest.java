package com.project.fitness.service;

import com.project.fitness.exceptions.AiServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeminiAiServiceTest {

    @Mock
    private ChatModel chatModel;

    private GeminiAiService geminiAiService;

    @BeforeEach
    void setUp() {
        geminiAiService = new GeminiAiService(chatModel);
        ReflectionTestUtils.setField(geminiAiService, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(geminiAiService, "modelName", "gemini-3.8-flash");
        ReflectionTestUtils.setField(geminiAiService, "fallbackModelName", "");
    }

    @Test
    void testGenerateResponse_ThrowsFriendlyMessageOn503() {
        when(chatModel.call(any(Prompt.class)))
                .thenThrow(new RuntimeException("503 - [{\"error\": {\"code\": 503, \"status\": \"UNAVAILABLE\"}}]"));

        AiServiceException ex = assertThrows(AiServiceException.class,
                () -> geminiAiService.generateResponse("sys", "hi"));

        assertTrue(ex.getMessage().contains("503"));
        assertTrue(ex.getMessage().contains("high demand"));
    }

    @Test
    void testGenerateResponse_UsesFallbackModelOn503WhenConfigured() {
        ReflectionTestUtils.setField(geminiAiService, "fallbackModelName", "gemini-fallback-test");
        ChatResponse fallbackResponse = new ChatResponse(List.of(new Generation(new AssistantMessage("Fallback reply"))));

        when(chatModel.call(any(Prompt.class)))
                .thenThrow(new RuntimeException("503 UNAVAILABLE"))
                .thenReturn(fallbackResponse);

        String result = geminiAiService.generateResponse("sys", "hi");

        assertEquals("Fallback reply", result);
        verify(chatModel, times(2)).call(any(Prompt.class));
    }
}
