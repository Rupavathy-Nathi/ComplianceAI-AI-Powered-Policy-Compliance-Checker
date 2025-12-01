package com.rupa.complianceai.service.impl;

import ai.onnxruntime.*;
import com.rupa.complianceai.service.EmbeddingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.nio.file.Paths;


import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.LongBuffer;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Slf4j
@Service
public class EmbeddingServiceImpl implements EmbeddingService {
    private static final Logger log = LoggerFactory.getLogger(EmbeddingServiceImpl.class);

    private static final int MAX_LEN = 256;

    private OrtEnvironment env;
    private OrtSession session;
    private Map<String, Integer> vocab;

    @PostConstruct
    public void loadModel() {
        try {
            env = OrtEnvironment.getEnvironment();

            // Load ONNX model
            String modelPath = Paths.get(
                    Objects.requireNonNull(
                            getClass().getClassLoader().getResource("models/model.onnx")
                    ).toURI()
            ).toString();

            session = env.createSession(modelPath, new OrtSession.SessionOptions());

            // Load vocab
            loadVocab();
            log.info("ONNX model + tokenizer loaded successfully");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load model: " + e.getMessage());
        }
    }

    private void loadVocab() {
        try {
            vocab = new HashMap<>();

            InputStream is = getClass().getClassLoader()
                    .getResourceAsStream("models/vocab.txt");

            assert is != null;
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            String line;
            int idx = 0;

            while ((line = br.readLine()) != null) {
                vocab.put(line.trim(), idx++);
            }

            br.close();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load vocab: " + e.getMessage());
        }
    }

   @Override
public List<Float> generateEmbedding(String text) {
    try {
        // 1️⃣ Tokenize
        int[] inputIds = tokenize(text);
        int[] attention = buildAttentionMask(inputIds);

        // 2️⃣ token_type_ids = zeros
        int[] tokenTypes = new int[MAX_LEN];

        long[] shape = new long[]{1, MAX_LEN};

        OnnxTensor inputTensor = OnnxTensor.createTensor(
                env,
                LongBuffer.wrap(Arrays.stream(inputIds).asLongStream().toArray()),
                shape
        );

        OnnxTensor attentionTensor = OnnxTensor.createTensor(
                env,
                LongBuffer.wrap(Arrays.stream(attention).asLongStream().toArray()),
                shape
        );

        OnnxTensor tokenTypeTensor = OnnxTensor.createTensor(
                env,
                LongBuffer.wrap(Arrays.stream(tokenTypes).asLongStream().toArray()),
                shape
        );

        Map<String, OnnxTensor> inputs = new HashMap<>();
        inputs.put("input_ids", inputTensor);
        inputs.put("attention_mask", attentionTensor);
        inputs.put("token_type_ids", tokenTypeTensor);

        // 3️⃣ Run inference
        OrtSession.Result result = session.run(inputs);

        // 4️⃣ Extract CLS token → shape: [1][256][384]
        float[][][] output = (float[][][]) result.get(0).getValue();
        float[] vector = output[0][0];  // CLS embedding

        // 5️⃣ Normalize
        float norm = 0f;
        for (float v : vector) norm += v * v;
        norm = (float) Math.sqrt(norm);

        List<Float> finalVec = new ArrayList<>();
        for (float v : vector) finalVec.add(v / norm);

        return finalVec;

    } catch (Exception e) {
        throw new RuntimeException("Embedding failed: " + e.getMessage());
    }
}


    // -------------------------
    // TOKENIZATION (Simple WordPiece)
    // -------------------------

    private int[] tokenize(String text) {
        List<Integer> tokens = new ArrayList<>();

        tokens.add(vocab.get("[CLS]"));

        for (String word : text.toLowerCase().split("\\s+")) {
            if (vocab.containsKey(word)) {
                tokens.add(vocab.get(word));
            } else {
                tokens.add(vocab.get("[UNK]"));
            }
        }

        tokens.add(vocab.get("[SEP]"));

        // Pad/truncate
        int[] padded = new int[MAX_LEN];
        Arrays.fill(padded, 0);

        for (int i = 0; i < Math.min(tokens.size(), MAX_LEN); i++) {
            padded[i] = tokens.get(i);
        }

        return padded;
    }

    private int[] buildAttentionMask(int[] inputIds) {
        int[] mask = new int[MAX_LEN];
        for (int i = 0; i < MAX_LEN; i++) {
            mask[i] = inputIds[i] == 0 ? 0 : 1;
        }
        return mask;
    }
}
