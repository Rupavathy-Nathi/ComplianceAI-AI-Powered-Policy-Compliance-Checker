package com.rupa.complianceai.controller;

import com.rupa.complianceai.service.LlmService;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/llm")
@RequiredArgsConstructor
public class LlmController {

    private final LlmService llmService;

  @PostMapping("/ask")
public String askModel(@RequestBody Map<String, String> body) {

    String prompt = body.get("prompt"); // read text from JSON

    String finalPrompt =
        "You are a Compliance Analysis Engine. " +
        "Analyze the following text and ALWAYS respond ONLY in this strict format:\n\n" +
        "Compliance Decision: (Compliant / Non-Compliant)\n" +
        "Risk Score: (0–100)\n" +
        "Risk Level: (Low / Medium / High)\n" +
        "Reason:\n" +
        "- Point 1\n" +
        "- Point 2\n" +
        "Recommendation:\n" +
        "- Recommendation 1\n" +
        "- Recommendation 2\n\n" +
        "Text to analyze:\n" + prompt;

    return llmService.generateAnswer(finalPrompt);
}



}