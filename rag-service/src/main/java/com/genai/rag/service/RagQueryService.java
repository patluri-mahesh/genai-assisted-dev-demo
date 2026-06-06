package com.genai.rag.service;

import com.genai.rag.embedding.EmbeddingService;
import com.genai.rag.model.*;
import com.genai.rag.vectorstore.InMemoryVectorStore;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG Query Service — the core of Retrieval-Augmented Generation.
 *
 * Flow:
 *   User Question -> Embed -> Vector Search -> Top-K Chunks -> Build Prompt -> LLM -> Answer
 *
 * Why RAG over plain LLM?
 *   - Grounds answers in YOUR documents
 *   - Reduces hallucination
 *   - Allows citing sources
 *   - Works with private/recent data the LLM was not trained on
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagQueryService {

    private final InMemoryVectorStore vectorStore;
    private final EmbeddingService embeddingService;
    private final ChatLanguageModel chatLanguageModel;
    private final QueryHistoryRepository queryHistoryRepository;

    public QueryResponse query(QueryRequest request) {
        long start = System.currentTimeMillis();
        log.info("Processing RAG query: {}", request.getQuestion());

        // Step 1: Embed the user's question
        float[] questionEmbedding = embeddingService.embed(request.getQuestion());

        // Step 2: Find most relevant chunks
        List<SourceChunk> relevantChunks = vectorStore.findSimilar(
            questionEmbedding, request.getMaxResults(), request.getMinScore());

        log.info("Found {} relevant chunks for query", relevantChunks.size());

        String answer;
        if (relevantChunks.isEmpty()) {
            answer = "I could not find relevant information in the uploaded documents. " +
                     "Please upload relevant documents first or try rephrasing your question.";
        } else {
            // Step 3: Build RAG prompt with retrieved context
            String prompt = buildRagPrompt(request.getQuestion(), relevantChunks);

            // Step 4: Call LLM with the grounded prompt
            answer = chatLanguageModel.generate(prompt);
        }

        long processingTime = System.currentTimeMillis() - start;

        // Step 5: Save to query history
        String sources = relevantChunks.stream()
            .map(SourceChunk::getSource).distinct()
            .collect(Collectors.joining(", "));

        QueryHistory history = QueryHistory.builder()
            .question(request.getQuestion()).answer(answer)
            .sourcesUsed(sources)
            .relevantChunksFound(relevantChunks.size())
            .processingTimeMs(processingTime)
            .build();
        queryHistoryRepository.save(history);

        return QueryResponse.builder()
            .question(request.getQuestion()).answer(answer)
            .sources(relevantChunks)
            .chunksRetrieved(relevantChunks.size())
            .processingTimeMs(processingTime)
            .build();
    }

    private String buildRagPrompt(String question, List<SourceChunk> chunks) {
        StringBuilder context = new StringBuilder();
        for (int i = 0; i < chunks.size(); i++) {
            SourceChunk chunk = chunks.get(i);
            context.append(String.format("[Source %d: %s]\n%s\n\n",
                i + 1, chunk.getSource(), chunk.getText()));
        }
        return "You are a helpful assistant. Answer ONLY using the context below.\n" +
               "If context lacks info, say so. Do not hallucinate. Cite sources.\n\n" +
               "CONTEXT:\n" + context +
               "QUESTION: " + question + "\n\nANSWER:";
    }
}