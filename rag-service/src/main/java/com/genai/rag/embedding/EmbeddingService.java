package com.genai.rag.embedding;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.data.segment.TextSegment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public float[] embed(String text) {
        Embedding embedding = embeddingModel.embed(text).content();
        return toFloatArray(embedding.vector());
    }

    public List<float[]> embedBatch(List<String> texts) {
        List<TextSegment> segments = texts.stream()
            .map(TextSegment::from).collect(Collectors.toList());
        return embeddingModel.embedAll(segments).content().stream()
            .map(e -> toFloatArray(e.vector()))
            .collect(Collectors.toList());
    }

    private float[] toFloatArray(List<Float> list) {
        float[] arr = new float[list.size()];
        for (int i = 0; i < list.size(); i++) arr[i] = list.get(i);
        return arr;
    }
}