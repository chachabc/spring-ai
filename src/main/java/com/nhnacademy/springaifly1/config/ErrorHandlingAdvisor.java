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
public class ErrorHandlingAdvisor implements CallAdvisor {

    @Override
    public @NonNull ChatClientResponse adviseCall(@NonNull ChatClientRequest request, @NonNull CallAdvisorChain chain) {
        try {
            return chain.nextCall(request);
        } catch (Exception e) {
            log.error("LLM 호출 실패", e);
            throw new RuntimeException("죄송합니다. 일시적인 오류가 발생했습니다. 잠시 후 다시 시도해주세요.", e);
        }
    }

    @Override
    public @NonNull String getName() {
        return "ErrorHandlingAdvisor";
    }

    @Override
    public int getOrder() {
        return 3;
    }
}