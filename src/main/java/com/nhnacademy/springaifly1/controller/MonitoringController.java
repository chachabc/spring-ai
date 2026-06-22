package com.nhnacademy.springaifly1.controller;

import com.nhnacademy.springaifly1.config.PerformanceMonitoringAdvisor;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
public class MonitoringController {

    private final PerformanceMonitoringAdvisor performanceMonitoringAdvisor;

    @GetMapping("/status")
    public String getStatistics() {
        performanceMonitoringAdvisor.printStatistics();
        return "통계가 콘솔에 출력되었습니다.";
    }

    @GetMapping("/status/reset")
    public String resetStatistics() {
        performanceMonitoringAdvisor.reset();
        return "통계가 초기화되었습니다.";
    }

}
