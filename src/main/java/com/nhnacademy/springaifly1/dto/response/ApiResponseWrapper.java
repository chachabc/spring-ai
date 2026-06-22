package com.nhnacademy.springaifly1.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 공공데이터 포털 API 응답 래퍼 (제네릭)
 *
 * 사용 예:
 *   ApiResponseWrapper<FlightInfoResponse>
 *   ApiResponseWrapper<AirportInfoResponse>
 *   ApiResponseWrapper<AirlineInfoResponse>
 */
@Data
public class ApiResponseWrapper<T> {

    @JsonProperty("response")
    private Response<T> response;

    @Data
    public static class Response<T> {
        @JsonProperty("header")
        private Header header;

        @JsonProperty("body")
        private Body<T> body;
    }

    @Data
    public static class Header {
        @JsonProperty("resultCode")
        private String resultCode;

        @JsonProperty("resultMsg")
        private String resultMessage;
    }

    @Data
    public static class Body<T> {
        @JsonProperty("items")
        private Items<T> items;

        @JsonProperty("numOfRows")
        private Integer numOfRows;

        @JsonProperty("pageNo")
        private Integer pageNo;

        @JsonProperty("totalCount")
        private Integer totalCount;
    }

    @Data
    public static class Items<T> {
        @JsonProperty("item")
        @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        private List<T> item;
    }

    public String getResultCode() {
        return response != null && response.header != null
                ? response.header.getResultCode()
                : null;
    }

    public String getResultMessage() {
        return response != null && response.header != null
                ? response.header.getResultMessage()
                : null;
    }

    public Integer getTotalCount() {
        return response != null && response.body != null
                ? response.body.getTotalCount()
                : null;
    }

    public List<T> getItems() {
        return response != null && response.body != null && response.body.items != null
                ? response.body.items.getItem()
                : null;
    }
}