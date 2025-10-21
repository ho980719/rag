package com.junho.rag.service;

import com.junho.rag.model.Document;
import com.junho.rag.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InMemoryVectorService {
    private final DocumentRepository documentRepository;

    // 메모리 벡터 저장
    private final Map<Long, float[]> vectorStore = new HashMap<>();

    // 청크와 벡터 함께 저장
    private final Map<Long, Document> chunkStore = new HashMap<>();

    // 초기화: DB 청크 불러와 vector화
    public void initialize() {
        List<Document> chunks = documentRepository.findAll();
        for (Document chunk : chunks) {
            float[] vector = embedText(chunk.getContent());
            vectorStore.put(chunk.getId(), vector);
            chunkStore.put(chunk.getId(), chunk);
        }
    }

    // 더미 embedding (실제 OpenAI embedding API 호출 가능)
    private float[] embedText(String text) {
        // 예시: 단순 hash 기반 임베딩 (MVP용)
        float[] vector = new float[128];
        int h = text.hashCode();
        Arrays.fill(vector, h % 1000 * 0.001f);
        return vector;
    }

    // Cosine similarity
    private float cosineSimilarity(float[] v1, float[] v2) {
        float dot = 0f, normA = 0f, normB = 0f;
        for (int i = 0; i < v1.length; i++) {
            dot += v1[i] * v2[i];
            normA += v1[i] * v1[i];
            normB += v2[i] * v2[i];
        }
        return dot / ((float) (Math.sqrt(normA) * Math.sqrt(normB)) + 1e-10f);
    }

    // Top-K 유사 청크 검색
    public List<Document> search(String query, int topK) {
        float[] queryVec = embedText(query);
        return vectorStore.entrySet().stream()
                .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(),
                        cosineSimilarity(queryVec, e.getValue())))
                .sorted((a, b) -> Float.compare(b.getValue(), a.getValue()))
                .limit(topK)
                .map(e -> chunkStore.get(e.getKey()))
                .collect(Collectors.toList());
    }
}
