package com.genai.rag.vectorstore;

import com.genai.rag.model.SourceChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-Memory Vector Store — stores text chunks + embeddings in memory.
 * Uses cosine similarity for nearest-neighbor search.
 * In production: replace with Pinecone, pgvector, or Weaviate.
 */
@Slf4j
@Component
public class InMemoryVectorStore {

    private final Map<String, VectorEntry> store = new ConcurrentHashMap<>();

    public void addEmbedding(String chunkId, String text, float[] embedding, String source) {
        store.put(chunkId, new VectorEntry(chunkId, text, embedding, source));
        log.debug("Added embedding for chunk: {}", chunkId);
    }

    public List<SourceChunk> findSimilar(float[] queryEmbedding, int topK, double minScore) {
        return store.values().stream()
            .map(entry -> SourceChunk.builder()
                .text(entry.text())
                .source(entry.source())
                .score(cosineSimilarity(queryEmbedding, entry.embedding()))
                .build())
            .filter(c -> c.getScore() >= minScore)
            .sorted(Comparator.comparingDouble(SourceChunk::getScore).reversed())
            .limit(topK)
            .collect(Collectors.toList());
    }

    public void removeBySource(String source) {
        store.entrySet().removeIf(e -> e.getValue().source().equals(source));
    }

    public int size() { return store.size(); }
    public void clear() { store.clear(); }

    private double cosineSimilarity(float[] a, float[] b) {
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private record VectorEntry(String id, String text, float[] embedding, String source) {}
}