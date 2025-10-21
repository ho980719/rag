package com.junho.rag.service;

import com.junho.rag.component.InMemoryVectorStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final InMemoryVectorStore vectorStore;
    private final LLMClient llmClient; // OpenAI API 호출용 서비스

    public String askQuestion(String question) {
        List<String> topChunks = vectorStore.search(question, 3);

        // 2. Prompt 구성
        String context = String.join("\n---\n", topChunks);

        String prompt = "너는 안내 챗봇이야.\n"
                + "다음 문서를 참고해서 질문에 답변해줘:\n"
                + context + "\n\n사용자 질문: " + question;

        // 3. LLM 호출
        return llmClient.generate(prompt);
    }
}
