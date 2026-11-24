package com.project.fitness.service;

import com.project.fitness.exceptions.AiServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class GeminiAiService {

    private final ChatModel chatModel;

    @Value("${spring.ai.openai.api-key:missing-key}")
    private String apiKey;

    @Value("${spring.ai.openai.chat.options.model:gemini-3.8-flash}")
    private String modelName;

    @Value("${spring.ai.openai.chat.options.fallback-model:}")
    private String fallbackModelName;

    @Autowired
    public GeminiAiService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String generateResponse(String systemPrompt, String userPrompt) {
        List<Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages.add(new SystemMessage(systemPrompt));
        }
        messages.add(new UserMessage(userPrompt));
        return executeChat(messages, "request to Gemini AI using model: " + modelName);
    }

    public String generateConversationResponse(String systemPrompt, List<Message> historyMessages, String currentMessage) {
        List<Message> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages.add(new SystemMessage(systemPrompt));
        }
        if (historyMessages != null) {
            messages.addAll(historyMessages);
        }
        messages.add(new UserMessage(currentMessage));
        return executeChat(messages, "conversation request to Gemini AI (" + messages.size() + " messages total)");
    }

    private String executeChat(List<Message> messages, String logContext) {
        validateConfiguration();
        try {
            log.info("Sending {}", logContext);
            return extractResponseText(chatModel.call(new Prompt(messages)));
        } catch (AiServiceException e) {
            throw e;
        } catch (Exception ex) {
            if (isTransientAvailabilityError(ex) && hasFallbackModel()) {
                String fallback = fallbackModelName.trim();
                log.warn("Primary model {} failed with transient availability error; retrying with fallback model {}", modelName, fallback);
                try {
                    Prompt fallbackPrompt = new Prompt(messages, OpenAiChatOptions.builder().model(fallback).build());
                    return extractResponseText(chatModel.call(fallbackPrompt));
                } catch (AiServiceException e) {
                    throw e;
                } catch (Exception fallbackEx) {
                    handleException(fallbackEx);
                    return null;
                }
            }
            handleException(ex);
            return null;
        }
    }

    private String extractResponseText(ChatResponse response) {
        if (response != null && response.getResult() != null && response.getResult().getOutput() != null) {
            String text = response.getResult().getOutput().getText();
            if (text != null && !text.isBlank()) {
                return text;
            }
        }
        throw new AiServiceException("Received empty response from Gemini AI.");
    }

    private boolean hasFallbackModel() {
        return fallbackModelName != null && !fallbackModelName.isBlank()
                && !fallbackModelName.trim().equalsIgnoreCase(modelName);
    }

    private boolean isTransientAvailabilityError(Exception ex) {
        String msg = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";
        return msg.contains("503") || msg.contains("unavailable") || msg.contains("high demand")
                || msg.contains("overloaded") || msg.contains("429") || msg.contains("resource_exhausted");
    }

    private void validateConfiguration() {
        if (apiKey == null || apiKey.isBlank() || "missing-key".equalsIgnoreCase(apiKey.trim())) {
            throw new AiServiceException("Google Gemini API key is not configured. Please set the GEMINI_API_KEY environment variable.");
        }
    }

    private void handleException(Exception ex) {
        log.error("Error communicating with Gemini AI: {}", ex.getMessage(), ex);
        String msg = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";
        if (msg.contains("503") || msg.contains("unavailable") || msg.contains("high demand") || msg.contains("overloaded")) {
            throw new AiServiceException("Gemini AI is temporarily experiencing high demand (503). Please wait a few moments and try again.", ex);
        }
        if (msg.contains("429") || msg.contains("quota") || msg.contains("rate limit") || msg.contains("resource_exhausted")) {
            throw new AiServiceException("Gemini AI API rate limit reached or quota exceeded. Please wait a few moments before trying again.", ex);
        }
        if (msg.contains("timeout") || msg.contains("timed out")) {
            throw new AiServiceException("Gemini AI API request timed out. Please check your network connection and try again.", ex);
        }
        if (msg.contains("401") || msg.contains("unauthorized") || msg.contains("api key")) {
            throw new AiServiceException("Invalid Gemini API key. Please check your GEMINI_API_KEY configuration.", ex);
        }
        throw new AiServiceException("AI service failure: " + ex.getMessage(), ex);
    }
}
