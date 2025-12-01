package com.rupa.complianceai.service;

import java.util.List;

public interface EmbeddingService {
    List<Float> generateEmbedding(String text);
}
