package com.nhnacademy.springaifly1.service.agent;

import com.nhnacademy.springaifly1.dto.response.AirlineInfoResponse;
import com.nhnacademy.springaifly1.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AirlineListAgent {

    private final ApiClientService apiClientService;

    public List<AirlineInfoResponse> getAirlineList() {
        log.info("AirlineListAgent: 항공사 목록 조회");
        return apiClientService.getAirlineList();
    }

    public String getAirlineId(String airlineName) {
        log.info("AirlineListAgent: 항공사 ID 조회 ({})", airlineName);
        return apiClientService.getAirlineList().stream()
                .filter(a -> a.getAirlineName() != null && a.getAirlineName().contains(airlineName))
                .map(AirlineInfoResponse::getAirlineId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("알 수 없는 항공사: " + airlineName));
    }
}
