package com.nhnacademy.springaifly1.config;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
public class PerformanceMonitoringAdvisor implements CallAdvisor {

    private final ConcurrentHashMap<String, AtomicInteger> callCounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> totalDurations = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> minDurations = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> maxDurations = new ConcurrentHashMap<>();

    @Override
    public @NonNull ChatClientResponse adviseCall(
            @NonNull ChatClientRequest request,
            @NonNull CallAdvisorChain chain) {
        long startTime = System.currentTimeMillis();
        String requestId = java.util.UUID.randomUUID().toString().substring(0, 8);

        try {
            ChatClientResponse response = chain.nextCall(request);

            long duration = System.currentTimeMillis() - startTime;
            recordCall("ChatClient", duration);
            log.info("요청 ID: {}, 실행 시간: {}ms", requestId, duration);

            return response;

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("요청 ID: {}, 실행 실패, 소요 시간: {}ms", requestId, duration, e);
            throw e;
        }
    }

    private void recordCall(String name, long duration) {
        callCounts.computeIfAbsent(name, k -> new AtomicInteger(0)).incrementAndGet();
        totalDurations.computeIfAbsent(name, k -> new AtomicLong(0)).addAndGet(duration);
        minDurations.computeIfAbsent(name, k -> new AtomicLong(Long.MAX_VALUE))
                .updateAndGet(current -> Math.min(current, duration));
        maxDurations.computeIfAbsent(name, k -> new AtomicLong(0))
                .updateAndGet(current -> Math.max(current, duration));
    }

    public void reset() {
        callCounts.clear();
        totalDurations.clear();
        minDurations.clear();
        maxDurations.clear();
        log.info("성능 통계가 초기화되었습니다.");
    }

    public void printStatistics() {
        log.info("==================== 성능 통계 ====================");

        callCounts.forEach((name, count) -> {
            long total = totalDurations.get(name).get();
            long min = minDurations.get(name).get();
            long max = maxDurations.get(name).get();
            double avg = (double) total / count.get();

            log.info("이름: {}", name);
            log.info("  호출 횟수: {}", count.get());
            log.info("  평균 실행 시간: {}ms", String.format("%.2f", avg));
            log.info("  최소/최대: {}ms / {}ms", min, max);
            log.info("--------------------------------------------------");
        });

        log.info("======================================================");
    }

    @Override
    public String getName() {
        return "performanceMonitoringAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
