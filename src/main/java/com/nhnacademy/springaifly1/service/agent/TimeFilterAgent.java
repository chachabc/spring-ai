package com.nhnacademy.springaifly1.service.agent;

import com.nhnacademy.springaifly1.dto.response.FlightInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 출발 시간 기준 항공편 필터링
 */
@Slf4j
@Service
public class TimeFilterAgent {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmm");

    public LocalTime parserTime(String timeInput) {
        if (timeInput == null || timeInput.isBlank()) {
            throw new IllegalArgumentException("시간을 입력해주세요");
        }

        String normalized = timeInput.trim().toLowerCase();

        // "오후 2시" 형식 처리
        if (normalized.contains("오후")) {
            String numbersOnly = normalized.replaceAll("[^0-9]", "");
            if (!numbersOnly.isEmpty()) {
                int hour = Integer.parseInt(numbersOnly);
                if (hour != 12) hour += 12;  // 오후 12시는 그대로 12, 나머지는 +12
                return LocalTime.of(hour, 0);
            }
        }


        // "오전 9시" 형식 처리
        if (normalized.contains("오전")) {
            String numbersOnly = normalized.replaceAll("[^0-9]", "");
            if (!numbersOnly.isEmpty()) {
                int hour = Integer.parseInt(numbersOnly);
                if (hour == 12) hour = 0;
                return LocalTime.of(hour, 0);
            }
        }

        // "HH:mm" 또는 "HHmm" 형식 처리
        String cleaned = normalized.replace(":", "");
        return LocalTime.parse(cleaned, TIME_FORMATTER);
    }

    public List<FlightInfoResponse> filterBeforeTime(List<FlightInfoResponse> flights, LocalTime beforeTime) {
        if (flights == null || flights.isEmpty()) {
            return List.of();
        }
        return flights.stream()
                .filter(f -> {
                    try {
                        String timePart = String.valueOf(f.getDepartureTime()).substring(8, 12);
                        LocalTime depTime = LocalTime.parse(timePart, TIME_FORMATTER);
                        return !depTime.isAfter(beforeTime);
                    } catch (Exception e) {
                        log.warn("시간 파싱 실패: {}", f.getDepartureTime(), e);
                        return false;
                    }
                })
                .collect(Collectors.toList());
    }

    public List<FlightInfoResponse> filterAfterTime(List<FlightInfoResponse> flights, LocalTime afterTime) {
        if (flights == null || flights.isEmpty()) {
            return List.of();
        }

        return flights.stream()
                .filter(flightInfoResponse -> {
                    try {
                        String timePart = String.valueOf(flightInfoResponse.getDepartureTime()).substring(8, 12);
                        LocalTime departureTime = LocalTime.parse(timePart, TIME_FORMATTER);
                        return !departureTime.isBefore(afterTime);
                    } catch (Exception e) {
                        log.warn("시간 파싱 실패: {}", flightInfoResponse.getDepartureTime(), e);
                        return false;
                    }
                })
                .collect(Collectors.toList());
    }
}
