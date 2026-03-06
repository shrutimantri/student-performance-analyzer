package com.example.studentagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.vertexai.VertexAiGeminiChatModel;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

import java.util.Map;

@SpringBootApplication
public class StudentAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentAgentApplication.class, args);
    }

    /**
     * Interface defining the AI Agent's capabilities.
     * LangChain4j will create an implementation at runtime that uses the configured ChatModel and Tools.
     */
    public interface StudentAgent {
        @SystemMessage("You are a helpful assistant analyzing student performance data. Use the provided tools to query the database and answer user questions.")
        String chat(@UserMessage String message);
    }

    /**
     * REST Controller
     */
    @RestController
    @RequestMapping("/api/chat")
    public static class ChatController {

        private final StudentAgent agent;

        @Autowired
        public ChatController(StudentAgent agent) {
            this.agent = agent;
        }

        @PostMapping
        public Map<String, String> chat(@RequestBody Map<String, String> payload) {
            String userMessage = payload.get("message");
            String response = agent.chat(userMessage);
            return Map.of("response", response);
        }
    }

    /**
     * Configuration for LangChain4j Chat Model (Gemini) and Agent Bean.
     */
    @Configuration
    public static class AiConfig {

        @org.springframework.beans.factory.annotation.Value("${langchain4j.vertex-ai-gemini.project-id}")
        private String gcpProjectId;

        @org.springframework.beans.factory.annotation.Value("${langchain4j.vertex-ai-gemini.region}")
        private String gcpRegion;

        @org.springframework.beans.factory.annotation.Value("${langchain4j.vertex-ai-gemini.model-name}")
        private String modelName;

        @Bean
        ChatLanguageModel chatLanguageModel() {
            return VertexAiGeminiChatModel.builder()
                    .project(gcpProjectId)
                    .location(gcpRegion)
                    .modelName(modelName)
                    .build();
        }

        @Bean
        StudentAgent studentAgent(ChatLanguageModel chatLanguageModel, StudentTools studentTools) {
            return AiServices.builder(StudentAgent.class)
                    .chatLanguageModel(chatLanguageModel)
                    .chatMemoryProvider(memoryId -> MessageWindowChatMemory.withMaxMessages(20))
                    .tools(studentTools)
                    .build();
        }
    }
}
