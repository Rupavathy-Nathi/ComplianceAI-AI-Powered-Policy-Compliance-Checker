package com.rupa.complianceai.service.impl;

import com.rupa.complianceai.service.LlmService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;

@Service
@RequiredArgsConstructor
public class LlmServiceImpl implements LlmService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String generateAnswer(String prompt) {
        try {
            String url = "http://localhost:11434/api/generate";

            JSONObject requestBody = new JSONObject();
            requestBody.put("model", "llama3.2");
            requestBody.put("prompt", prompt);
            requestBody.put("stream", false);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(url, entity, String.class);

            JSONObject json = new JSONObject(response.getBody());
            return json.getString("response");

        } catch (Exception e) {
            e.printStackTrace();
            return "LLM Error: " + e.getMessage();
        }
    }
}
