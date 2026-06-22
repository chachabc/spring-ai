package com.nhnacademy.springaifly1.service.agent;

import com.nhnacademy.springaifly1.dto.response.FlightInfoResponse;
import com.nhnacademy.springaifly1.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 항공편 검색 A2A 에이전트
 *
 * 여러 하위 에이전트를 조율:
 * - DateParserAgent: 날짜 파싱
 * - AirportCodeAgent: 공항 코드 변환
 * - TimeFilterAgent: 시간 필터링
 * - PriceFilterAgent: 가격 필터링
 * - GroupingAgent: 항공사별 그룹핑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FlightSearchAgent {

    private final ApiClientService apiClientService;
    private final DateParserAgent dateParserAgent;
    private final AirportCodeAgent airportCodeAgent;
    private final TimeFilterAgent timeFilterAgent;
    private final PriceFilterAgent priceFilterAgent;
    private final GroupingAgent groupingAgent;

    /**
     * 항공편을 검색하여 항공사별로 그룹핑합니다.
     *
     * @param departure
     * @param arrival
     * @param date
     * @return
     */
    public Map<String, List<FlightInfoResponse>> searchAndGroupByAirline(
            String departure, String arrival, String date
    ) {
        // 1. DateParserAgent: 날짜 파상 ("내일" -> "20260303")
        String parsedDate = dateParserAgent.parseDate(date);

        // 2. AirportCodeAgent: 공항 코드 변환 ("광주" -> "NAARKJJ")
        String depAirportId = airportCodeAgent.getAirportCode(departure);
        String arrAirportId = airportCodeAgent.getAirportCode(arrival);

        // 3. API 호출
        List<FlightInfoResponse> flightInfoResponses = apiClientService.getFlightSchedule(
                depAirportId, arrAirportId, parsedDate
        );

        // 4. Grouping: 항공사별 그룹핑
        return groupingAgent.groupByAirline(flightInfoResponses);
    }

    /**
     * 가격 필터를 적용하여 항공편을 검색합니다.
     *
     * @param departure
     * @param arrival
     * @param date
     * @param afterTime
     * @return
     */
    public Map<String, List<FlightInfoResponse>> searchWithTimeFilter(
            String departure, String arrival, String date, String afterTime
    ) {
        Map<String, List<FlightInfoResponse>> grouped = searchAndGroupByAirline(departure, arrival, date);

        LocalTime filterTime = timeFilterAgent.parserTime(afterTime);

        return grouped.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> timeFilterAgent.filterAfterTime(entry.getValue(), filterTime)
                ));
    }

    public Map<String, List<FlightInfoResponse>> searchWithPriceFilter(
            String departure, String arrival, String date, Integer minPrice, Integer maxPrice
    ) {
        Map<String, List<FlightInfoResponse>> grouped =
                searchAndGroupByAirline(departure, arrival, date);

        return grouped.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> priceFilterAgent.filterByPriceRange(
                                entry.getValue(), minPrice, maxPrice
                        )
                ));
    }
}
