package com.genai.rag.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangChainConfig {

    @Value("${app.openai.api-key:#{null}}")
    private String openAiApiKey;

    @Value("${app.openai.model:gpt-3.5-turbo}")
    private String openAiModel;

    @Bean
    public EmbeddingModel embeddingModel() {
        return new AllMiniLmL6V2EmbeddingModel();
    }

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        if (openAiApiKey != null && !openAiApiKey.isBlank()) {
            return OpenAiChatModel.builder()
                .apiKey(openAiApiKey).modelName(openAiModel)
                .temperature(0.1).maxTokens(1000).build();
        }
        return userMessage -> "[DEMO MODE] Set OPENAI_API_KEY for real answers. " +
            "Document retrieval and embedding work normally without an API key.";
    }
}