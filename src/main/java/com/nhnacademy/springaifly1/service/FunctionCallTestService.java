package com.nhnacademy.springaifly1.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class FunctionCallTestService {

    private final ChatClient chatClient;

    public FunctionCallTestService(
            @Qualifier("geminiChatClientBuilder") ChatClient.Builder geminiChatClientBuilder
    ) {
        this.chatClient = geminiChatClientBuilder.build();
    }

    public String testFunctionCalling(String userMessage) {
        return chatClient.prompt()
                .system("당신은 한국 국내선 항공편 검색 도우미입니다. 반드시 한국어로만 답변하세요.")
                .user(userMessage)
                .call()
                .content();
    }
}
