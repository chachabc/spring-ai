package com.nhnacademy.springaifly1.service;

import com.nhnacademy.springaifly1.dto.response.A2ASearchResponse;
import com.nhnacademy.springaifly1.dto.response.FlightInfoResponse;
import com.nhnacademy.springaifly1.tool.ToolResultCapture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * A2A 방식 자연어 검색 서비스
 *
 * LLM Function Calling으로 어떤 Tool을 호출할지 LLM이 스스로 판단합니다.
 * Coordinator 방식과의 차이: 코드가 순서를 지정하지 않고 LLM이 자율적으로 결정합니다.
 */
@Slf4j
@Service
public class A2ANaturalLanguageService {

    private final ChatClient ollamaClient;
    private final ChatClient geminiClient;

    public A2ANaturalLanguageService(
            @Qualifier("ollamaChatClientBuilder") ChatClient.Builder ollamaBuilder,
            @Qualifier("geminiChatClientBuilder") ChatClient.Builder geminiBuilder
    ) {
        this.ollamaClient = ollamaBuilder.build();
        this.geminiClient = geminiBuilder.build();
    }

    /**
     * A2A 방식으로 항공편을 검색합니다.
     *
     * 동작 흐름:
     * 1. LLM이 사용자 요청을 분석
     * 2. LLM이 적절한 MCP Tool(searchFlightByAirline 등)을 자율 호출
     * 3. Tool 실행 결과가 ToolResultCapture(ThreadLocal)에 저장됨
     * 4. getAndClear()로 캡처된 데이터를 수거해 응답 반환
     *
     * @param message 사용자 자연어 요청
     * @param model   "ollama" 또는 "gemini" (기본값: ollama)
     */
    public A2ASearchResponse searchAndParse(String message, String model) {
        log.info("A2A 검색 시작 (model={}): {}", model, message);

        try {
            ChatClient chatClient = "gemini".equalsIgnoreCase(model) ? geminiClient : ollamaClient;

            String content = chatClient.prompt()
                    .system(buildSystemPrompt())
                    .user(message)
                    .call()
                    .content();

            // Tool 실행 결과 수거 (반드시 호출해야 ThreadLocal 누수 방지)
            Map<String, Object> capturedData = ToolResultCapture.getAndClear();
            log.info("캡처된 Tool 결과: {} 건", capturedData.size());

            if (capturedData.isEmpty()) {
                return A2ASearchResponse.fail("Tool 호출 결과가 없습니다. 출발지와 도착지를 포함해 다시 요청해주세요.");
            }

            Map<String, List<FlightInfoResponse>> flightData = unwrapFlightData(capturedData);
            if (flightData.isEmpty()) {
                return A2ASearchResponse.fail("해당 조건의 항공편이 없습니다.");
            }

            String resultMessage = (content != null && !content.isBlank()) ? content : "항공편 검색이 완료되었습니다.";
            return A2ASearchResponse.success(resultMessage, flightData);

        } catch (Exception e) {
            log.error("A2A 검색 실패 (model={}): {}", model, e.getMessage(), e);
            ToolResultCapture.getAndClear(); // 에러 시에도 ThreadLocal 정리
            return A2ASearchResponse.fail("검색 중 오류가 발생했습니다: " + e.getMessage());
        }
    }

    private String buildSystemPrompt() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return String.format("""
                당신은 한국 국내선 항공편 검색 도우미입니다.
                오늘 날짜는 %s입니다.

                사용자 요청을 분석하여 적절한 Tool을 호출하세요:
                - searchFlightByAirline: 일반 항공편 검색 (날짜, 출발지, 도착지)
                - searchFlightsByPriceRange: 가격 조건이 있는 검색 (추가로 minPrice/maxPrice)

                Tool 호출 후 검색 결과를 한국어로 요약해서 답변하세요.
                """, today);
    }

    @SuppressWarnings("unchecked")
    private Map<String, List<FlightInfoResponse>> unwrapFlightData(Map<String, Object> capturedData) {
        return capturedData.values().stream()
                .filter(v -> v instanceof Map)
                .map(v -> (Map<String, List<FlightInfoResponse>>) v)
                .findFirst()
                .orElse(Map.of());
    }
}
