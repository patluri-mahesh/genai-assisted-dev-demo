package com.genai.rag;

import com.genai.rag.model.SourceChunk;
import com.genai.rag.vectorstore.InMemoryVectorStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

class InMemoryVectorStoreTest {

    private InMemoryVectorStore vectorStore;

    @BeforeEach
    void setUp() { vectorStore = new InMemoryVectorStore(); }

    @Test
    void findSimilar_ReturnsClosestVectors() {
        float[] e1 = {1.0f, 0.0f, 0.0f};
        float[] e2 = {0.9f, 0.1f, 0.0f};
        float[] e3 = {0.0f, 1.0f, 0.0f};

        vectorStore.addEmbedding("c1", "Java microservices", e1, "doc1.txt");
        vectorStore.addEmbedding("c2", "Spring Boot patterns", e2, "doc1.txt");
        vectorStore.addEmbedding("c3", "Python ML basics", e3, "doc2.txt");

        float[] query = {0.95f, 0.05f, 0.0f};
        List<SourceChunk> results = vectorStore.findSimilar(query, 2, 0.5);

        assertThat(results).hasSize(2);
        assertThat(results.get(0).getText()).isEqualTo("Java microservices");
        assertThat(results.get(0).getScore()).isGreaterThan(results.get(1).getScore());
    }

    @Test
    void findSimilar_FiltersLowScores() {
        vectorStore.addEmbedding("c1", "text", new float[]{1, 0, 0}, "doc.txt");
        List<SourceChunk> results = vectorStore.findSimilar(new float[]{0, 1, 0}, 5, 0.8);
        assertThat(results).isEmpty();
    }

    @Test
    void removeBySource_RemovesCorrectEntries() {
        vectorStore.addEmbedding("c1", "t1", new float[]{1, 0}, "a.txt");
        vectorStore.addEmbedding("c2", "t2", new float[]{0, 1}, "b.txt");
        vectorStore.addEmbedding("c3", "t3", new float[]{1, 1}, "a.txt");
        vectorStore.removeBySource("a.txt");
        assertThat(vectorStore.size()).isEqualTo(1);
    }

    @Test
    void clear_EmptiesStore() {
        vectorStore.addEmbedding("c1", "text", new float[]{1, 0}, "doc.txt");
        vectorStore.clear();
        assertThat(vectorStore.size()).isEqualTo(0);
    }
}