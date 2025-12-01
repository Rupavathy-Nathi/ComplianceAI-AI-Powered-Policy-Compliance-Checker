package com.rupa.complianceai.controller;

import com.rupa.complianceai.dto.PolicyUploadResponse;
import com.rupa.complianceai.service.PolicyIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/api/policies")
@RequiredArgsConstructor
public class PolicyUploadController {

    private final PolicyIngestionService policyIngestionService;

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> uploadPolicy(
            @RequestParam("name") String name,
            @RequestParam("category") String category,
            @RequestParam("description") String description,
            @RequestParam("uploadedBy") String uploadedBy,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            PolicyUploadResponse response = policyIngestionService.uploadPolicy(
                    file, name, category, description, uploadedBy
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(
                    "Error while uploading policy: " + e.getMessage()
            );
        }
    }
}
