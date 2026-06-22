package com.nhnacademy.springaifly1.controller;

import com.nhnacademy.springaifly1.service.SimpleChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatTestController {

    private final SimpleChatService chatService;

    /**
     *  Ollama로 질문하기
     *
     * @param question question
     * @return response
     */
    @GetMapping("/ollama")
    public String askOllama(@RequestParam String question) {
        long startTime = System.currentTimeMillis();

        String response = chatService.askOllama(question);

        long endTime = System.currentTimeMillis();
        String duration = (endTime - startTime) / 1000.0 + "sec";

        return "[Ollama Response (" + duration + ")]\n" + response;
    }

    /**
     * Gemini로 질문하기
     * @param question question
     * @return response
     */
    @GetMapping("/gemini")
    public String askGemini(@RequestParam String question) {
        long startTime = System.currentTimeMillis();

        String response = chatService.askGemini(question);

        long endTime = System.currentTimeMillis();
        String duration = (endTime - startTime) / 1000.0 + "sec";

        return "[Gemini Response (" + duration + ")]\n" + response;
    }
}
