package com.nhnacademy.springaifly1.controller;

import com.nhnacademy.springaifly1.dto.response.A2ASearchResponse;
import com.nhnacademy.springaifly1.service.A2ANaturalLanguageService;
import com.nhnacademy.springaifly1.service.orchestration.NaturalLanguageOrchestrationService;
import com.nhnacademy.springaifly1.service.orchestration.OrchestrationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 자연어 항공편 검색 컨트롤러
 *
 * /search    → Coordinator 방식 (개발자가 순서 지정, Step 9)
 * /search/a2a → A2A 방식 (LLM이 Tool 자율 선택, Step 10)
 */
@Slf4j
@RestController
@RequestMapping("/api/nl-search")
@RequiredArgsConstructor
public class NaturalLanguageSearchController {

    private final NaturalLanguageOrchestrationService orchestrationService;
    private final A2ANaturalLanguageService a2aService;

    /**
     * Coordinator 방식: 개발자가 정의한 순서대로 Agent를 호출합니다.
     *
     * POST /api/nl-search/search
     * Body: { "message": "제주에서 광주 가는 내일 항공편 알려줘" }
     */
    @PostMapping("/search")
    public OrchestrationResult search(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        log.info("Coordinator 방식 검색 요청: {}", message);
        return orchestrationService.orchestrateFlightSearch(message);
    }

    /**
     * A2A 방식: LLM이 어떤 Tool을 호출할지 자율적으로 결정합니다.
     *
     * POST /api/nl-search/search/a2a?model=ollama
     * Body: { "message": "제주에서 광주 가는 내일 항공편 알려줘" }
     */
    @PostMapping("/search/a2a")
    public A2ASearchResponse searchA2A(
            @RequestBody Map<String, String> request,
            @RequestParam(defaultValue = "ollama") String model
    ) {
        String message = request.get("message");
        log.info("A2A 방식 검색 요청 (model={}): {}", model, message);
        return a2aService.searchAndParse(message, model);
    }
}
