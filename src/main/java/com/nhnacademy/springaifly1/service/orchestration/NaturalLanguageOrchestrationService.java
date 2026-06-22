package com.nhnacademy.springaifly1.service.orchestration;

import com.nhnacademy.springaifly1.dto.response.FlightInfoResponse;
import com.nhnacademy.springaifly1.service.agent.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 자연어 항공편 검색 오케스트레이션 서비스 (Coordinator 패턴)
 *
 * 10단계로 여러 A2A 에이전트를 순서대로 조율합니다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NaturalLanguageOrchestrationService {

    private final LlmAnalysisService llmAnalysisService;
    private final DateParserAgent dateParserAgent;
    private final AirportCodeAgent airportCodeAgent;
    private final FlightSearchAgent flightSearchAgent;
    private final TimeFilterAgent timeFilterAgent;
    private final PriceFilterAgent priceFilterAgent;
    private final GroupingAgent groupingAgent;

    public OrchestrationResult orchestrateFlightSearch(String message) {
        log.info("오케스트레이션 시작: {}", message);

        // ① 1단계: 자연어 → 파라미터 Map
        log.info("단계 1: LLM 파라미터 추출");
        Map<String, Object> params = llmAnalysisService.extractFlightSearchParams(message);

        // ② 2단계: 필수 파라미터 검증
        log.info("단계 2: 파라미터 검증 (추출된 파라미터: {})", params);
        if (!params.containsKey("departure") || !params.containsKey("arrival")) {
            return OrchestrationResult.error("출발 공항과 도착 공항을 명확히 입력해주세요.");
        }

        String departure = (String) params.get("departure");
        String arrival   = (String) params.get("arrival");

        // ③ 3단계: 날짜 파싱 ("내일" → "20260614")
        log.info("단계 3: 날짜 처리");
        String dateStr   = (String) params.getOrDefault("date", LocalDate.now().toString());
        String parsedDate = dateParserAgent.parseDate(dateStr);
        log.info("날짜: {} → {}", dateStr, parsedDate);

        // ④ 4단계: 공항 코드 변환 ("광주" → "NAARKJJ")
        log.info("단계 4: 공항 코드 변환");
        String depCode = airportCodeAgent.getAirportCode(departure);
        String arrCode = airportCodeAgent.getAirportCode(arrival);
        log.info("공항: {} → {}, {} → {}", departure, depCode, arrival, arrCode);

        // ⑤ 5단계: 항공편 검색 후 flat list로 변환
        log.info("단계 5: 항공편 검색");
        List<FlightInfoResponse> flights = flightSearchAgent
                .searchAndGroupByAirline(depCode, arrCode, parsedDate)
                .values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
        log.info("검색 결과: {}편", flights.size());

        // ⑥ 6단계: 시간 필터링 (이후)
        if (params.containsKey("afterTime")) {
            log.info("단계 6: {} 이후 필터링", params.get("afterTime"));
            LocalTime afterTime = LocalTime.parse((String) params.get("afterTime"));
            flights = timeFilterAgent.filterAfterTime(flights, afterTime);
            log.info("필터 후: {}편", flights.size());
        }

        // ⑦ 7단계: 시간 필터링 (이전)
        if (params.containsKey("beforeTime")) {
            log.info("단계 7: {} 이전 필터링", params.get("beforeTime"));
            LocalTime beforeTime = LocalTime.parse((String) params.get("beforeTime"));
            flights = timeFilterAgent.filterBeforeTime(flights, beforeTime);
            log.info("필터 후: {}편", flights.size());
        }

        // ⑧ 8단계: 가격 필터링
        if (params.containsKey("minPrice") || params.containsKey("maxPrice")) {
            log.info("단계 8: 가격 필터링");
            Integer minPrice = extractPrice(params, "minPrice");
            Integer maxPrice = extractPrice(params, "maxPrice");
            flights = priceFilterAgent.filterByPriceRange(flights, minPrice, maxPrice);
            log.info("가격 필터({}~{}) 후: {}편", minPrice, maxPrice, flights.size());
        }

        // ⑨ 9단계: 항공사별 그룹핑
        log.info("단계 9: 항공사별 그룹핑");
        Map<String, List<FlightInfoResponse>> grouped = groupingAgent.groupByAirline(flights);

        // ⑩ 10단계: 결과 변환 (FlightInfoResponse → Map)
        log.info("단계 10: 결과 변환");
        Map<String, List<Map<String, Object>>> result = grouped.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().stream()
                                .map(this::convertToMap)
                                .collect(Collectors.toList())
                ));

        log.info("오케스트레이션 완료: {}개 항공사", result.size());
        return OrchestrationResult.success(params, result);
    }

    private Map<String, Object> convertToMap(FlightInfoResponse flight) {
        Map<String, Object> map = new HashMap<>();
        map.put("flightId", flight.getFlightId());
        map.put("airlineName", flight.getAirlineName());
        map.put("departureTime", flight.getDepartureTime());
        map.put("arrivalTime", flight.getArrivalTime());
        map.put("economyCharge", flight.getEconomyCharge());
        map.put("prestigeCharge", flight.getPrestigeCharge());
        map.put("departureAirport", flight.getDepartureAirport());
        map.put("arrivalAirport", flight.getArrivalAirport());
        return map;
    }

    private Integer extractPrice(Map<String, Object> params, String key) {
        Object val = params.get(key);
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).intValue();
        try { return Integer.parseInt(val.toString()); } catch (NumberFormatException e) { return null; }
    }
}