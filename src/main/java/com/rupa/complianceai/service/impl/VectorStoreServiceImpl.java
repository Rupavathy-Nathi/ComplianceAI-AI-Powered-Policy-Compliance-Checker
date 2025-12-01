package com.rupa.complianceai.service.impl;

import com.rupa.complianceai.service.EmbeddingService;
import com.rupa.complianceai.service.VectorStoreService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
public class VectorStoreServiceImpl implements VectorStoreService {

    private final RestTemplate restTemplate;
    private final EmbeddingService embeddingService;

    @Value("${vector.db.url}")
    private String qdrantBaseUrl;          // e.g. http://localhost:6333

    private static final String COLLECTION_NAME = "policy_chunks";
    private static final int VECTOR_SIZE = 384; // all-MiniLM-L6-v2 embedding size

    @PostConstruct
    public void init() {
        System.out.println("Initializing Qdrant collection: " + COLLECTION_NAME);

        String collectionUrl = qdrantBaseUrl + "/collections/" + COLLECTION_NAME;

        // 1️⃣ Check if collection exists
        try {
            restTemplate.getForObject(collectionUrl, Map.class);
            System.out.println("Qdrant collection already exists: " + COLLECTION_NAME);
            return;
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() != HttpStatus.NOT_FOUND) {
                throw new RuntimeException("Failed to check Qdrant collection: " + e.getMessage(), e);
            }
        }

        // 2️⃣ Create collection
        try {
            Map<String, Object> vectors = new HashMap<>();
            vectors.put("size", VECTOR_SIZE);
            vectors.put("distance", "Cosine");

            Map<String, Object> body = new HashMap<>();
            body.put("vectors", vectors);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    collectionUrl,
                    HttpMethod.PUT,
                    entity,
                    Map.class
            );

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Failed to create Qdrant collection: HTTP " + response.getStatusCode());
            }

            System.out.println("Created Qdrant collection: " + COLLECTION_NAME);

        } catch (Exception e) {
            throw new RuntimeException("Error creating Qdrant collection: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveChunkEmbedding(Long policyId,
                                   int chunkIndex,
                                   String chunkText,
                                   List<Float> embedding) {

        String pointsUrl = qdrantBaseUrl + "/collections/" + COLLECTION_NAME + "/points";

        // Generate valid UUID for Qdrant ID
        String pointId = UUID.randomUUID().toString();

        // Qdrant payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("policyId", policyId);
        payload.put("chunkIndex", chunkIndex);
        payload.put("text", chunkText);

        // Create Qdrant point
        Map<String, Object> point = new HashMap<>();
        point.put("id", pointId);           // ❗ FIXED — must be UUID
        point.put("vector", embedding);
        point.put("payload", payload);

        Map<String, Object> body = new HashMap<>();
        body.put("points", List.of(point));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                pointsUrl,
                HttpMethod.PUT,
                entity,
                Map.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Failed to upsert point into Qdrant: HTTP " + response.getStatusCode());
        }

        System.out.println("Saved chunk " + chunkIndex + " | UUID: " + pointId);
    }

    @Override
    public List<Map<String, Object>> searchSimilarChunks(String queryText, int topK) {

        List<Float> queryEmbedding = embeddingService.generateEmbedding(queryText);

        String searchUrl = qdrantBaseUrl + "/collections/" + COLLECTION_NAME + "/points/search";

        Map<String, Object> body = new HashMap<>();
        body.put("vector", queryEmbedding);
        body.put("limit", topK);
        body.put("with_payload", true);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                searchUrl,
                entity,
                Map.class
        );

        Map<?, ?> respBody = response.getBody();
        if (respBody == null || respBody.get("result") == null) {
            return List.of();
        }

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rawResults =
                (List<Map<String, Object>>) respBody.get("result");

        List<Map<String, Object>> results = new ArrayList<>();
        for (Map<String, Object> hit : rawResults) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", hit.get("id"));
            item.put("score", hit.get("score"));
            item.put("payload", hit.get("payload"));
            results.add(item);
        }

        return results;
    }
}
