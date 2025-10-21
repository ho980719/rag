package com.junho.rag.service;

import com.junho.rag.component.InMemoryVectorStore;
import com.junho.rag.model.Document;
import com.junho.rag.repository.DocumentRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentLoaderService {

    private final DocumentRepository documentRepository;
    private final EmbeddingService embeddingService;
    private final InMemoryVectorStore vectorStore;

    @PostConstruct
    public void loadDocuments() {
        log.debug("📥 Loading documents from DB...");

        List<Document> docs = documentRepository.findAll();
        for (Document doc : docs) {
            double[] embedding = embeddingService.embed(doc.getContent());
            vectorStore.add(doc.getId(), doc.getContent(), embedding);
        }

        log.debug("✅ Loaded " + docs.size() + " documents into memory.");
    }
}
