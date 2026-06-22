package com.nhnacademy.springaifly1.service.orchestration;

import lombok.Getter;

import java.util.List;
import java.util.Map;

@Getter
public class OrchestrationResult {

    private final boolean success;
    private final String errorMessage;
    private final Map<String, Object> extractedParams;
    private final Map<String, List<Map<String, Object>>> flights;

    private OrchestrationResult(boolean success, String errorMessage,
                                 Map<String, Object> extractedParams,
                                 Map<String, List<Map<String, Object>>> flights) {
        this.success = success;
        this.errorMessage = errorMessage;
        this.extractedParams = extractedParams;
        this.flights = flights;
    }

    public static OrchestrationResult success(Map<String, Object> params,
                                               Map<String, List<Map<String, Object>>> flights) {
        return new OrchestrationResult(true, null, params, flights);
    }

    public static OrchestrationResult error(String message) {
        return new OrchestrationResult(false, message, null, null);
    }
}