package com.rupa.complianceai.dto;

import lombok.Data;
import java.util.List;

@Data
public class EmbeddingResponse {

    private List<Embedding> embeddings;

    @Data
    public static class Embedding {
        private List<Float> values;
    }
}
