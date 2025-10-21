package com.junho.rag.component;

import com.junho.rag.model.Document;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class InMemoryVectorStore {

    private final Map<Long, String> contentMap = new HashMap<>();
    private final Map<Long, double[]> vectorMap = new HashMap<>();

    public void add(Long id, String content, double[] vector) {
        contentMap.put(id, content);
        vectorMap.put(id, vector);
    }

    public List<String> search(String queryText, int topK) {
        double[] queryVector = getEmbedding(queryText);

        return vectorMap.entrySet().stream()
                .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(),
                        cosineSimilarity(queryVector, e.getValue())))
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(topK)
                .map(e -> contentMap.get(e.getKey())) // String 반환
                .collect(Collectors.toList());
    }


    private double cosineSimilarity(double[] a, double[] b) {
        double dot = 0.0, normA = 0.0, normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += Math.pow(a[i], 2);
            normB += Math.pow(b[i], 2);
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private double[] getEmbedding(String text) {
        double[] vector = new double[128]; // 128차원 벡터

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));

            // 해시를 반복적으로 벡터에 매핑
            for (int i = 0; i < vector.length; i++) {
                vector[i] = (hash[i % hash.length] & 0xFF) / 255.0;
            }
        } catch (Exception e) {
            // 혹시 모를 예외 시 랜덤으로 생성
            Random random = new Random();
            for (int i = 0; i < vector.length; i++) {
                vector[i] = random.nextDouble();
            }
        }

        return vector;
    }

    // 유사도 계산용 내부 클래스
    private static class DocumentScore {
        Long documentId;
        double score;

        public DocumentScore(Long documentId, double score) {
            this.documentId = documentId;
            this.score = score;
        }
    }
}

