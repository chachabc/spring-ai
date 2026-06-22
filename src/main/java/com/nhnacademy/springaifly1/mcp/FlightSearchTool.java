package com.nhnacademy.springaifly1.mcp;

import com.nhnacademy.springaifly1.dto.response.FlightInfoResponse;
import com.nhnacademy.springaifly1.service.agent.FlightSearchAgent;
import com.nhnacademy.springaifly1.tool.ToolResultCapture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightSearchTool {

    private final FlightSearchAgent flightSearchAgent;

    @Tool(
            description = "항공편을 검색하여 항공사별로 그룹핑하여 반환합니다. " +
                    "공항 이름(예: 광주, 제주, 김포)을 그대로 입력하면 내부에서 코드 변환을 자동 처리합니다. " +
                    "별도로 공항 코드나 항공사 ID를 조회할 필요 없이 이 도구 하나로 검색이 완료됩니다. " +
                    "날짜는 '내일', '모레', '2026-07-01' 형식을 지원합니다. " +
                    "빠른 응답을 위해 항공사별 최대 3편만 반환합니다.")
    public Map<String, List<FlightInfoResponse>> searchFlightByAirline(
            @ToolParam(description = "출발 공항 이름 (예: 광주, 김포, 제주)") String departure,
            @ToolParam(description = "도착 공항 이름 (예: 제주, 김포, 부산)") String arrival,
            @ToolParam(description = "날짜 (예: 내일, 모레, 2025-05-05)") String date
    ) {
        log.info("MCP 호출: searchFlightByAirline(departure={}, arrival={}, date={})", departure, arrival, date);

        // A2A: Coordinator -> FlightSearchAgent
        Map<String, List<FlightInfoResponse>> allFlights =
                flightSearchAgent.searchAndGroupByAirline(departure, arrival, date);

        // 항공사별 최대 3편만 반환 (LLM 타임아웃 방지)
        Map<String, List<FlightInfoResponse>> limitedFlights = new HashMap<>();
        allFlights.forEach((airline, flights) -> {
            if (flights.size() > 3)  {
                limitedFlights.put(airline, flights.subList(0, 3));
            } else {
                limitedFlights.put(airline, flights);
            }
        });

        log.info("MCP Tool 응답: {}개 항공사, {}편 (제한됨)",
                limitedFlights.size(), limitedFlights.values().stream().mapToInt(List::size).sum());

        ToolResultCapture.capture("searchFlightsByAirline", limitedFlights);
        return limitedFlights;
    }

    @Tool(
            description = "특정 가격 범위 내의 항공편을 검색하여 항공사별로 그룹핑합니다. " +
                    "공항 이름(예: 광주, 제주, 김포)을 그대로 입력하면 내부에서 코드 변환을 자동 처리합니다. " +
                    "별도로 공항 코드나 항공사 ID를 조회할 필요 없이 이 도구 하나로 검색이 완료됩니다. " +
                    "예산에 맞는 항공편만 필터링하여 제공합니다. " +
                    "최소 가격과 최대 가격은 선택 사항입니다."
    )
    public Map<String, List<FlightInfoResponse>> searchFlightsByPriceRange(
            @ToolParam(description = "출발 공항 이름 (예: 광주, 김포, 제주)") String departure,
            @ToolParam(description = "도착 공항 이름 (예: 제주, 김포, 부산)") String arrival,
            @ToolParam(description = "날짜 (예: 내일, 모레, 2020-12-12)") String date,
            @ToolParam(description = "최소 가격 (선택사항, 예: 30000)") Integer minPrice,
            @ToolParam(description = "최대 가격 (선택사항, 예: 70000)") Integer maxPrice
    ) {
        log.info("MCP Tool 호출: searchFlightsByPrice(departure={}, arrival={}, date={}, minPrice={}, maxPrice={})",
                departure, arrival, date, minPrice, maxPrice);

        // A2A: Coordinator -> PriceFilterAgent -> FlightSearchAgent -> GroupingAgent
        Map<String, List<FlightInfoResponse>> result =
                flightSearchAgent.searchWithPriceFilter(departure, arrival, date, minPrice, maxPrice);
        ToolResultCapture.capture("searchFlightsByPriceRange", result);
        return result;
    }
}

