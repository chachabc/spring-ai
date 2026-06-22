package com.nhnacademy.springaifly1.service.agent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.MonthDay;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * 날짜 파싱 A2A 에이전트
 *
 * 지원하는 표현: "오늘", "내일", "모레", "글피", "2026-03-25", "6월 19일", "6/19"
 */
@Slf4j
@Service
public class DateParserAgent {

    private static final DateTimeFormatter API_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter INPUT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final List<DateTimeFormatter> YEAR_FORMATTERS = List.of(
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),
        DateTimeFormatter.ofPattern("yyyy.MM.dd")
    );

    private static final List<DateTimeFormatter> MONTH_DAY_FORMATTERS = List.of(
        DateTimeFormatter.ofPattern("M월 d일"),
        DateTimeFormatter.ofPattern("M/d")
    );

    public String parseDate(String dateInput) {
        if (dateInput == null || dateInput.isBlank()) {
            return LocalDate.now().format(API_DATE_FORMATTER);
        }

        String normalized = dateInput.trim();

        if (normalized.matches("\\d{8}")) {
            return normalized;
        }

        return switch (normalized) {
            case "오늘" -> LocalDate.now().format(API_DATE_FORMATTER);
            case "내일" -> LocalDate.now().plusDays(1).format(API_DATE_FORMATTER);
            case "모레", "내일모레" -> LocalDate.now().plusDays(2).format(API_DATE_FORMATTER);
            case "글피" -> LocalDate.now().plusDays(3).format(API_DATE_FORMATTER);
            default -> parseSpecificDate(normalized);
        };
    }

    private String parseSpecificDate(String dateInput) {
        // yyyy-MM-dd
        try {
            return LocalDate.parse(dateInput, INPUT_DATE_FORMATTER).format(API_DATE_FORMATTER);
        } catch (DateTimeParseException ignored) {}

        // 연도 포함 형식 (yyyy/MM/dd, yyyy.MM.dd)
        for (DateTimeFormatter fmt : YEAR_FORMATTERS) {
            try {
                return LocalDate.parse(dateInput, fmt).format(API_DATE_FORMATTER);
            } catch (DateTimeParseException ignored) {}
        }

        // 연도 없는 형식 (M월 d일, M/d) → 올해 기준, 과거면 내년
        int currentYear = LocalDate.now().getYear();
        for (DateTimeFormatter fmt : MONTH_DAY_FORMATTERS) {
            try {
                MonthDay md = MonthDay.parse(dateInput, fmt);
                LocalDate date = md.atYear(currentYear);
                if (date.isBefore(LocalDate.now())) {
                    date = md.atYear(currentYear + 1);
                }
                log.debug("날짜 파싱 성공: {} -> {}", dateInput, date);
                return date.format(API_DATE_FORMATTER);
            } catch (DateTimeParseException ignored) {}
        }

        log.warn("날짜 파싱 실패, 오늘 날짜 사용: {}", dateInput);
        return LocalDate.now().format(API_DATE_FORMATTER);
    }
}
