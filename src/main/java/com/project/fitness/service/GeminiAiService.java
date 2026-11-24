package com.project.fitness.service;

import com.project.fitness.exceptions.AiServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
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

    @Value("${spring.ai.openai.chat.options.model:gemini-1.5-flash}")
    private String modelName;

    @Autowired
    public GeminiAiService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String generateResponse(String systemPrompt, String userPrompt) {
        validateConfiguration();
        try {
            List<Message> messages = new ArrayList<>();
            if (systemPrompt != null && !systemPrompt.isBlank()) {
                messages.add(new SystemMessage(systemPrompt));
            }
            messages.add(new UserMessage(userPrompt));

            Prompt prompt = new Prompt(messages);
            log.info("Sending request to Gemini AI using model: {}", modelName);
            ChatResponse response = chatModel.call(prompt);

            if (response != null && response.getResult() != null && response.getResult().getOutput() != null) {
                String text = response.getResult().getOutput().getText();
                if (text != null && !text.isBlank()) {
                    return text;
                }
            }
            throw new AiServiceException("Received empty response from Gemini AI.");
        } catch (AiServiceException e) {
            throw e;
        } catch (Exception ex) {
            handleException(ex);
            return null;
        }
    }

    public String generateConversationResponse(String systemPrompt, List<Message> historyMessages, String currentMessage) {
        validateConfiguration();
        try {
            List<Message> messages = new ArrayList<>();
            if (systemPrompt != null && !systemPrompt.isBlank()) {
                messages.add(new SystemMessage(systemPrompt));
            }
            if (historyMessages != null) {
                messages.addAll(historyMessages);
            }
            messages.add(new UserMessage(currentMessage));

            Prompt prompt = new Prompt(messages);
            log.info("Sending conversation request to Gemini AI ({} messages total)", messages.size());
            ChatResponse response = chatModel.call(prompt);

            if (response != null && response.getResult() != null && response.getResult().getOutput() != null) {
                String text = response.getResult().getOutput().getText();
                if (text != null && !text.isBlank()) {
                    return text;
                }
            }
            throw new AiServiceException("Received empty response from Gemini AI.");
        } catch (AiServiceException e) {
            throw e;
        } catch (Exception ex) {
            handleException(ex);
            return null;
        }
    }

    private void validateConfiguration() {
        if (apiKey == null || apiKey.isBlank() || "missing-key".equalsIgnoreCase(apiKey.trim())) {
            throw new AiServiceException("Google Gemini API key is not configured. Please set the GEMINI_API_KEY environment variable.");
        }
    }

    private void handleException(Exception ex) {
        log.error("Error communicating with Gemini AI: {}", ex.getMessage(), ex);
        String msg = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";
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
