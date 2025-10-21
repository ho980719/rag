package com.junho.rag.service;

import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {
    public double[] embed(String text) {
        return text.chars().mapToDouble(c -> (double) (c % 10) / 10.0).toArray();
    }
}
