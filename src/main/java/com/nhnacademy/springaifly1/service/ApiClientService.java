package com.nhnacademy.springaifly1.service;

import com.nhnacademy.springaifly1.config.DataGoKrApiProperties;
import com.nhnacademy.springaifly1.dto.response.AirlineInfoResponse;
import com.nhnacademy.springaifly1.dto.response.AirportInfoResponse;
import com.nhnacademy.springaifly1.dto.response.ApiResponseWrapper;
import com.nhnacademy.springaifly1.dto.response.FlightInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiClientService {

    private final DataGoKrApiProperties properties;
    private final RestClient restClient = RestClient.create();

    private String encodeParam(String param) {
        try {
            return URLEncoder.encode(param, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.warn("파라미터 인코딩 실패: {}", param);
            return param;
        }
    }

    public List<FlightInfoResponse> getFlightSchedule(
            String depAirportId, String arrAirportId, String depPlandTime
    ) {
        String url = properties.getUrl() + "/GetFlightOpratInfoList" +
                "?serviceKey=" + properties.getServiceKey() +
                "&pageNo=1" +
                "&numOfRows=100" +
                "&_type=json" +
                "&depAirportId=" + encodeParam(depAirportId) +
                "&arrAirportId=" + encodeParam(arrAirportId) +
                "&depPlandTime=" + encodeParam(depPlandTime);

        log.info("항공편 API 호출: {}", url);

        try {
            ApiResponseWrapper<FlightInfoResponse> response = restClient.get()
                    .uri(URI.create(url))
                    .retrieve()
                    .body(new ParameterizedTypeReference<ApiResponseWrapper<FlightInfoResponse>>() {});
            return extractItems(response, "항공편");
        } catch (Exception e) {
            log.error("항공편 API 호출 실패: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public List<AirportInfoResponse> getAirportList() {
        String url = properties.getUrl() + "/GetArprtList" +
                "?serviceKey=" + properties.getServiceKey() +
                "&pageNo=1" +
                "&numOfRows=100" +
                "&_type=json";

        log.info("공항 목록 API 호출: {}", url);

        try {
            ApiResponseWrapper<AirportInfoResponse> response = restClient.get()
                    .uri(URI.create(url))
                    .retrieve()
                    .body(new ParameterizedTypeReference<ApiResponseWrapper<AirportInfoResponse>>() {});
            return extractItems(response, "공항");
        } catch (Exception e) {
            log.error("공항 목록 API 호출 실패: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    public List<AirlineInfoResponse> getAirlineList() {
        String url = properties.getUrl() + "/GetAirmanList" +
                "?serviceKey=" + properties.getServiceKey() +
                "&pageNo=1" +
                "&numOfRows=100" +
                "&_type=json";

        log.info("항공사 목록 API 호출: {}", url);

        try {
            ApiResponseWrapper<AirlineInfoResponse> response = restClient.get()
                    .uri(URI.create(url))
                    .retrieve()
                    .body(new ParameterizedTypeReference<ApiResponseWrapper<AirlineInfoResponse>>() {});
            return extractItems(response, "항공사");
        } catch (Exception e) {
            log.error("항공사 목록 API 호출 실패: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    private <T> List<T> extractItems(ApiResponseWrapper<T> response, String label) {
        if (response != null && "00".equals(response.getResultCode())) {
            log.info("{} {} 건 조회 완료", label, response.getTotalCount());
            return response.getItems() != null ? response.getItems() : Collections.emptyList();
        }
        log.warn("{} API 호출 실패: {}", label, response != null ? response.getResultMessage() : null);
        return Collections.emptyList();
    }
}