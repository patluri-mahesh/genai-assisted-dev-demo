package com.genai.rag.model;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QueryRequest {
    @NotBlank(message = "Question cannot be blank")
    private String question;
    private int maxResults = 3;
    private double minScore = 0.6;
}