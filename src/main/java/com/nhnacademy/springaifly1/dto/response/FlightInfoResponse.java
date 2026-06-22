package com.nhnacademy.springaifly1.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 항공편 정보 응답 DTO
 *
 * 공공 데이터 포털 API 응답을 매핑합니다.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightInfoResponse {

    @JsonProperty("vihicleId")
    private String flightId;

    @JsonProperty("airlineNm")
    private String airlineName;

    @JsonProperty("depPlandTime")
    private Long departureTime;

    @JsonProperty("arrPlandTime")
    private Long arrivalTime;

    @JsonProperty("economyCharge")
    private Integer economyCharge;

    @JsonProperty("prestigeCharge")
    private Integer prestigeCharge;

    @JsonProperty("depAirportNm")
    private String departureAirport;

    @JsonProperty("arrAirportNm")
    private String arrivalAirport;

}
