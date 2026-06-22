package com.nhnacademy.springaifly1.controller;

import com.nhnacademy.springaifly1.service.FunctionCallTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class FunctionalCallTestController {

    private final FunctionCallTestService testService;

    @GetMapping("/function-calling")
    public String testFunctionCalling(@RequestParam String message) {
        return testService.testFunctionCalling(message);
    }
}
