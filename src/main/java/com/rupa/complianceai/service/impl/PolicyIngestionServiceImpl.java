package com.rupa.complianceai.service.impl;

import com.rupa.complianceai.dto.PolicyUploadResponse;
import com.rupa.complianceai.model.PolicyDocument;
import com.rupa.complianceai.repository.PolicyRepository;
import com.rupa.complianceai.service.EmbeddingService;
import com.rupa.complianceai.service.PdfProcessingService;
import com.rupa.complianceai.service.PolicyIngestionService;
import com.rupa.complianceai.service.VectorStoreService;
import com.rupa.complianceai.utils.ChunkingUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PolicyIngestionServiceImpl implements PolicyIngestionService {

    private final PolicyRepository policyRepository;
    private final PdfProcessingService pdfProcessingService;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public PolicyUploadResponse uploadPolicy(
            MultipartFile file,
            String name,
            String category,
            String description,
            String uploadedBy
    ) {

        log.info("=== Policy Upload Started ===");

        try {

            // 1️⃣ Create upload folder
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                log.info("Created upload directory: {}", uploadPath);
            }

            // 2️⃣ Save file
            String cleanedName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path targetPath = uploadPath.resolve(cleanedName);

            Files.copy(
                    file.getInputStream(),
                    targetPath,
                    StandardCopyOption.REPLACE_EXISTING
            );

            log.info("File saved: {}", targetPath);

            // 3️⃣ Save DB metadata
            PolicyDocument policy = new PolicyDocument();
            policy.setName(name);
            policy.setCategory(category);
            policy.setDescription(description);
            policy.setUploadedBy(uploadedBy);
            policy.setFilePath(targetPath.toString());
            policy.setFileSizeBytes(file.getSize());
            policy.setContentType(file.getContentType());

            PolicyDocument saved = policyRepository.save(policy);
            log.info("Policy metadata saved. ID={}", saved.getId());

            // 4️⃣ Extract text
            String extractedText = pdfProcessingService.extractText(targetPath.toString());
            log.info("PDF text extracted. Length={}", extractedText.length());

            // 5️⃣ Chunking
            List<String> chunks = ChunkingUtils.chunkText(extractedText, 500);
            log.info("Total chunks created: {}", chunks.size());

            // Preview only first few chunks for debug
            for (int i = 0; i < Math.min(2, chunks.size()); i++) {
                log.info("Chunk {} preview: {}", i, chunks.get(i).substring(0, Math.min(200, chunks.get(i).length())));
            }

            // 6️⃣ Generate embeddings + save in vector DB
            for (int i = 0; i < chunks.size(); i++) {

                log.info("Generating embedding for chunk {}...", i);

                List<Float> vector = embeddingService.generateEmbedding(chunks.get(i));

                log.info("Embedding size={}", vector.size());

                vectorStoreService.saveChunkEmbedding(
                        saved.getId(),
                        i,
                        chunks.get(i),
                        vector
                );

                log.info("Chunk {} successfully stored in vector DB", i);
            }

            // 7️⃣ Final response
            return new PolicyUploadResponse(
                    saved.getId(),
                    saved.getName(),
                    "Policy uploaded and indexed successfully!"
            );

        } catch (Exception e) {
            log.error("UPLOAD FAILED: {}", e.getMessage(), e);
            throw new RuntimeException("Upload failed: " + e.getMessage());
        }
    }
}
