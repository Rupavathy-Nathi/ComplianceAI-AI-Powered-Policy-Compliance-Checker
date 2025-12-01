package com.rupa.complianceai.service;

import java.util.List;
import java.util.Map;

public interface VectorStoreService {

    // Save a chunk embedding (uses List<Float>, not float[])
    void saveChunkEmbedding(Long policyId,
                            int chunkIndex,
                            String chunkText,
                            List<Float> embedding);

    // Search similar chunks
    List<Map<String, Object>> searchSimilarChunks(String queryText, int topK);
}
