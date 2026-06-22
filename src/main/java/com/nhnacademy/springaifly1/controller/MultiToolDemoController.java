package com.nhnacademy.springaifly1.controller;

import com.nhnacademy.springaifly1.service.MultiToolDemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class MultiToolDemoController {

    private final MultiToolDemoService multiToolDemoService;

    // 단일 Tool: 계산기만 사용
    // 예시: "5 곱하기 3000은?"
    @GetMapping("/calc")
    public Map<String, Object> calculate(@RequestParam String question) {
        return multiToolDemoService.calculate(question);
    }

    // 단일 Tool: 날짜 변환만 사용
    // 예시: "모레는 무슨 날짜야?"
    @GetMapping("/date")
    public Map<String, Object> parseDate(@RequestParam String question) {
        return multiToolDemoService.parseDate(question);
    }

    // 다중 Tool: 날짜 + 계산기 동시 사용
    // 예시: "3일 뒤 날짜를 알려주고, 물건 5개를 개당 3000원에 사면 총 얼마야?"
    @GetMapping("/multi")
    public Map<String, Object> multiTool(@RequestParam String question) {
        return multiToolDemoService.multiTool(question);
    }
}