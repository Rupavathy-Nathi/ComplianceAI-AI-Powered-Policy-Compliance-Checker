package com.rupa.complianceai.controller;

import com.rupa.complianceai.service.VectorStoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class SearchController {

    private final VectorStoreService vectorStoreService;

    @GetMapping("/search")
    public List<Map<String, Object>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "3") int topK
    ) {
        return vectorStoreService.searchSimilarChunks(query, topK);
    }
}
