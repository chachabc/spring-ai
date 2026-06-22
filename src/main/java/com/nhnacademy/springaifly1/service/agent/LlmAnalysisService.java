package com.nhnacademy.springaifly1.service.agent;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 자연어 파라미터 추출 에이전트
 *
 * 전략: 정규식(빠름) → LLM(정확, 복잡한 문장용) 순으로 시도
 */
@Slf4j
@Service
public class LlmAnalysisService {

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public LlmAnalysisService(
            @Qualifier("ollamaChatClientBuilder") ChatClient.Builder builder,
            ObjectMapper objectMapper
    ) {
        this.chatClient = builder.build();
        this.objectMapper = objectMapper;
    }

    /**
     * 자연어 메시지에서 항공편 검색 파라미터를 추출합니다.
     *
     * @return departure, arrival, date, afterTime, beforeTime, minPrice, maxPrice (해당 항목만 포함)
     */
    public Map<String, Object> extractFlightSearchParams(String message) {
        // 1단계: 정규식으로 빠르게 추출 (LLM 호출 불필요)
        try {
            Map<String, Object> parsed = parseWithRegex(message);
            if (parsed.containsKey("departure") && parsed.containsKey("arrival")) {
                log.info("정규식 파싱 성공: {}", parsed);
                return parsed;
            }
        } catch (Exception e) {
            log.warn("정규식 파싱 실패, LLM 시도: {}", e.getMessage());
        }

        // 2단계: LLM으로 추출 (복잡한 문장 처리)
        try {
            Map<String, Object> result = extractWithLlm(message);
            log.info("LLM 파싱 성공: {}", result);
            return result;
        } catch (Exception e) {
            log.error("LLM 파싱 실패, 정규식 부분 결과 반환: {}", e.getMessage());
            return parseWithRegex(message);
        }
    }

    private Map<String, Object> parseWithRegex(String message) {
        Map<String, Object> params = new HashMap<>();

        // 출발지 + 도착지: "X에서 Y" 패턴으로 한 번에 추출
        Matcher depArrMatcher = Pattern.compile("([가-힣]{2,5})(?:공항)?에서\\s+([가-힣]{2,5})").matcher(message);
        if (depArrMatcher.find()) {
            params.put("departure", depArrMatcher.group(1));
            params.put("arrival", depArrMatcher.group(2));
        } else {
            Matcher depMatcher = Pattern.compile("([가-힣]{2,5})(?:공항)?에서").matcher(message);
            if (depMatcher.find()) params.put("departure", depMatcher.group(1));
        }

        // 날짜: 상대 표현 → 절대 날짜는 DateParserAgent가 처리
        Matcher relDateMatcher = Pattern.compile("(오늘|내일모레|내일|모레|글피)").matcher(message);
        if (relDateMatcher.find()) {
            params.put("date", relDateMatcher.group(1));
        } else {
            // "2026년 6월 19일" 형식
            Matcher korDateMatcher = Pattern.compile("(\\d{4})년\\s*(\\d{1,2})월\\s*(\\d{1,2})일").matcher(message);
            if (korDateMatcher.find()) {
                params.put("date", String.format("%s-%02d-%02d",
                        korDateMatcher.group(1),
                        Integer.parseInt(korDateMatcher.group(2)),
                        Integer.parseInt(korDateMatcher.group(3))));
            } else {
                // "2026-06-19" 형식
                Matcher isoMatcher = Pattern.compile("\\d{4}-\\d{2}-\\d{2}").matcher(message);
                if (isoMatcher.find()) params.put("date", isoMatcher.group());
            }
        }

        // 이후 시간: "오후 2시 이후", "오전 10시 이후", "14:00 이후"
        Matcher afterMatcher = Pattern.compile("(?:(오후|오전)\\s*)?(\\d{1,2})시\\s*이후").matcher(message);
        if (afterMatcher.find()) {
            params.put("afterTime", toHHmm(afterMatcher.group(1), afterMatcher.group(2)));
        } else {
            Matcher hhmmAfterMatcher = Pattern.compile("(\\d{1,2}):(\\d{2})\\s*이후").matcher(message);
            if (hhmmAfterMatcher.find()) {
                params.put("afterTime", String.format("%02d:%s",
                        Integer.parseInt(hhmmAfterMatcher.group(1)), hhmmAfterMatcher.group(2)));
            }
        }

        // 이전 시간: "오후 6시 이전", "18:00 이전"
        Matcher beforeMatcher = Pattern.compile("(?:(오후|오전)\\s*)?(\\d{1,2})시\\s*이전").matcher(message);
        if (beforeMatcher.find()) {
            params.put("beforeTime", toHHmm(beforeMatcher.group(1), beforeMatcher.group(2)));
        }

        // 최소 가격: "5만원 이상", "50000원 이상", "최소 50000원"
        Matcher minMatcher = Pattern.compile("(\\d+)\\s*만\\s*원\\s*이상|(\\d[\\d,]*)\\s*원\\s*이상|최소\\s*(\\d[\\d,]*)\\s*원").matcher(message);
        if (minMatcher.find()) {
            params.put("minPrice", parsePrice(minMatcher.group(1), minMatcher.group(2), minMatcher.group(3)));
        }

        // 최대 가격: "5만원 이하", "50000원 이하", "최대 50000원"
        Matcher maxMatcher = Pattern.compile("(\\d+)\\s*만\\s*원\\s*이하|(\\d[\\d,]*)\\s*원\\s*이하|최대\\s*(\\d[\\d,]*)\\s*원").matcher(message);
        if (maxMatcher.find()) {
            params.put("maxPrice", parsePrice(maxMatcher.group(1), maxMatcher.group(2), maxMatcher.group(3)));
        }

        return params;
    }

    private Map<String, Object> extractWithLlm(String message) throws Exception {
        String prompt = """
                항공편 검색 요청에서 파라미터를 추출해서 JSON으로만 응답하세요.
                없는 항목은 포함하지 마세요. JSON만 출력하세요.

                요청: %s

                {
                  "departure": "출발 공항명(한글, 예: 광주)",
                  "arrival": "도착 공항명(한글, 예: 제주)",
                  "date": "날짜(예: 오늘, 내일, 2026-06-19, 2026년 6월 19일)",
                  "afterTime": "HH:mm 형식(예: 14:00, 이 시각 이후 출발만 검색)",
                  "beforeTime": "HH:mm 형식(이 시각 이전 출발만 검색)",
                  "minPrice": 최소금액숫자,
                  "maxPrice": 최대금액숫자
                }
                """.formatted(message);

        String response = chatClient.prompt().user(prompt).call().content();
        log.debug("LLM 응답: {}", response);

        // JSON 블록 추출 (마크다운 코드블록 대응)
        String json = response.trim();
        int start = json.indexOf('{');
        int end = json.lastIndexOf('}');
        if (start != -1 && end != -1) {
            json = json.substring(start, end + 1);
        }

        return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
    }

    private String toHHmm(String meridiem, String hourStr) {
        int hour = Integer.parseInt(hourStr);
        if ("오후".equals(meridiem) && hour != 12) hour += 12;
        if ("오전".equals(meridiem) && hour == 12) hour = 0;
        return String.format("%02d:00", hour);
    }

    private int parsePrice(String manWon, String won, String minMaxWon) {
        if (manWon != null) return Integer.parseInt(manWon) * 10000;
        if (won != null) return Integer.parseInt(won.replace(",", ""));
        return Integer.parseInt(minMaxWon.replace(",", ""));
    }
}