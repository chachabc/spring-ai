package com.nhnacademy.springaifly1.prompt;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;

@RequiredArgsConstructor
public class Prompt {

    private final ChatClient ollamaClient;
    private final ChatClient geminiChatClient;

    public String askWithSystemPrompt(String question) {
        return ollamaClient.prompt()
                .system("너는 항공편 검색 도우미야. 친절하게 답변해줘")
                .user(question)
                .call()
                .content();
    }
}
