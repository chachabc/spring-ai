package com.nhnacademy.springaifly1.config;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RetryAdvisor implements CallAdvisor {

    // Spring AI의 CallAdvisorChain은 단방향 1회용이므로 루프 재호출 불가.
    // 재시도는 application.yml의 spring.ai.retry.max-attempts로 제어.
    @Override
    public @NonNull ChatClientResponse adviseCall(@NonNull ChatClientRequest request, @NonNull CallAdvisorChain chain) {
        try {
            return chain.nextCall(request);
        } catch (Exception e) {
            log.warn("LLM 호출 실패 (spring.ai.retry 설정으로 재시도): {}", e.getMessage());
            throw e;
        }
    }

    @Override
    public @NonNull String getName() {
        return "RetryAdvisor";
    }

    @Override
    public int getOrder() {
        return 2;
    }
}