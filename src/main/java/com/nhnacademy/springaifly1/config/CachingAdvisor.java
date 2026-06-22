package com.nhnacademy.springaifly1.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CachingAdvisor implements CallAdvisor {

    private final Cache<String, ChatClientResponse> cache =
            Caffeine.newBuilder()
                    .maximumSize(100)
                    .expireAfterWrite(10, TimeUnit.MINUTES)
                    .build();

    @Override
    public @NonNull ChatClientResponse adviseCall(@NonNull ChatClientRequest request, @NonNull CallAdvisorChain chain) {
        String cacheKey = request.prompt().getInstructions().stream()
                .map(m -> m.getMessageType() + ":" + m.getText())
                .collect(Collectors.joining("|"));

        ChatClientResponse cached = cache.getIfPresent(cacheKey);
        if (cached != null) {
            log.info("캐시 히트: {}", cacheKey);
            return cached;
        }

        ChatClientResponse response = chain.nextCall(request);
        cache.put(cacheKey, response);

        return response;
    }

    @Override
    public @NonNull String getName() {
        return "CachingAdvisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }
}