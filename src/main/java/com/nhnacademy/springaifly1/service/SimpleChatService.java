package com.nhnacademy.springaifly1.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class SimpleChatService {

    private final ChatClient ollamaClient;
    private final ChatClient geminiChatClient;

    /**
     * 생성자 주입
     * 1. Spring이 ChatClient.Builder Bean을 찾음.
     * 2. @Primary가 붙은 ollamaChatClientBuilder를 자동 주입
     * 3. builder.build()로 ChatClient 생성
     *
     * @param ollamaChatClientBuilder ollamaChatClientBuilder.build()
     * @param geminiChatClientBuilder geminiChatClientBuilder.build()
     */
    public SimpleChatService(
            ChatClient.Builder ollamaChatClientBuilder,
            ChatClient.Builder geminiChatClientBuilder
    ) {
        this.ollamaClient = ollamaChatClientBuilder.build();
        this.geminiChatClient = geminiChatClientBuilder.build();
    }

    /**
     * Ollama로 질문
     * 1. 프롬프트 빌더 시작
     * 2. 사용자 질문 설정
     * 3. LLM 호출 (동기, blocking)
     * 4. 응답 내용 반환 (String)
     *
     * @param question 사용자 질문
     * @return LLM 답변
     */
    public String askOllama(String question) {
        return ollamaClient.prompt()
                .user(question)
                .call()
                .content();
    }

    /**
     * Gemini로 질문
     * Ollama와 동일한 API를 사용
     * 모델만 바꾸면 코드는 그대로 사용이 가능
     *
     * @param question 사용자 질문
     * @return LLM 답변
     */
    public String askGemini(String question) {
        return geminiChatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}
