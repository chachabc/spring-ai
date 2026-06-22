package com.nhnacademy.springaifly1.config;

import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.content.Content;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class CustomLoggingAdvisor implements CallAdvisor {

    private final Map<String, Long> startTimeMap = new HashMap<>();

    @Override
    public @NonNull String getName() {
        return "CustomLoggingAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public @NonNull ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        String requestId = java.util.UUID.randomUUID().toString().substring(0, 8);
        startTimeMap.put(requestId, System.currentTimeMillis());

        String userContent = request.prompt().getInstructions().stream()
                .map(Content::getText)
                .findFirst()
                .orElse("unknown");

        log.info("========================================");
        log.info("요청 ID: {}", requestId);
        log.info("사용자 요청: {}", userContent);
        log.info("========================================");

        try {
            ChatClientResponse response = chain.nextCall(request);

            long duration = System.currentTimeMillis() - startTimeMap.get(requestId);

            log.info("========================================");
            log.info("응답 ID: {}", requestId);
            log.info("전체 실행 시간: {}ms", duration);
            log.info("응답 내용: {}", response.chatResponse().getResult().getOutput().getText());
            log.info("========================================");

            return response;

        } finally {
            startTimeMap.remove(requestId);
        }
    }
}