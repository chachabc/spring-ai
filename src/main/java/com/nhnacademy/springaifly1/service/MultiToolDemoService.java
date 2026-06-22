package com.nhnacademy.springaifly1.service;

import com.nhnacademy.springaifly1.tool.ToolResultCapture;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class MultiToolDemoService {

    private final ChatClient chatClient;

    public MultiToolDemoService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    // 단일 Tool: 계산만
    public Map<String, Object> calculate(String question) {
        String llmAnswer = chatClient.prompt()
                .user(question)
                .call()
                .content();

        Map<String, Object> toolResults = ToolResultCapture.getAndClear();
        toolResults.put("llmAnswer", llmAnswer);
        return toolResults;
    }

    // 단일 Tool: 날짜만
    public Map<String, Object> parseDate(String question) {
        String llmAnswer = chatClient.prompt()
                .user(question)
                .call()
                .content();

        Map<String, Object> toolResults = ToolResultCapture.getAndClear();
        toolResults.put("llmAnswer", llmAnswer);
        return toolResults;
    }

    // 다중 Tool: 날짜 + 계산 동시 사용
    public Map<String, Object> multiTool(String question) {
        String llmAnswer = chatClient.prompt()
                .user(question)
                .call()
                .content();

        // LLM이 호출한 모든 Tool의 결과가 담겨 있음
        Map<String, Object> toolResults = ToolResultCapture.getAndClear();
        toolResults.put("llmAnswer", llmAnswer);
        return toolResults;
    }
}