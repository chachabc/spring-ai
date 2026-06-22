package com.nhnacademy.springaifly1.tool;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP Tool 호출 결과를 캡처하는 유틸리티
 *
 * LLM이 Tool을 호출하면 반환값을 ThreadLocal에 저장합니다.
 * 서비스 계층에서 캡처된 결과를 읽어 응답의 data 필드에 사용합니다.
 */
public final class ToolResultCapture {

    private static final ThreadLocal<Map<String, Object>> RESULTS = new ThreadLocal<>();

    private ToolResultCapture() {}

    public static void capture(String toolName, Object result) {
        if (RESULTS.get() == null) {
            RESULTS.set(new HashMap<>());
        }
        RESULTS.get().put(toolName, result);
    }

    public static Map<String, Object> getAndClear() {
        Map<String, Object> results = RESULTS.get();
        RESULTS.remove();
        return results != null ? results : new HashMap<>();
    }
}