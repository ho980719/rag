package com.junho.rag.service;

import org.springframework.stereotype.Service;

@Service
public class LLMClient {
    public String generate(String prompt) {
        // MVP: 더미 응답
        return "LLM 응답: " + prompt.substring(0, Math.min(50, prompt.length())) + "...";

        /*
        실제 OpenAI API 호출 예시:
        RestTemplate rt = new RestTemplate();
        // POST 요청으로 GPT-4/3.5 API 호출
        */
    }
}
