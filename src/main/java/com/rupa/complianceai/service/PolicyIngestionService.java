package com.rupa.complianceai.service;

import com.rupa.complianceai.dto.PolicyUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface PolicyIngestionService {

    PolicyUploadResponse uploadPolicy(MultipartFile file,
                                      String name,
                                      String category,
                                      String description,
                                      String uploadedBy);

}
