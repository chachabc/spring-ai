package com.nhnacademy.springaifly1.service.agent;

import com.nhnacademy.springaifly1.dto.response.AirportInfoResponse;
import com.nhnacademy.springaifly1.service.ApiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AirportListAgent {

    private final ApiClientService apiClientService;
    private final AirportCodeAgent airportCodeAgent;

    public List<AirportInfoResponse> getAirportList() {
        log.info("AirportListAgent: 공항 목록 조회");
        return apiClientService.getAirportList();
    }

    public String getAirportCode(String airportName) {
        log.info("AirportListAgent: 공항 코드 조회 ({})", airportName);
        return airportCodeAgent.getAirportCode(airportName);
    }
}
