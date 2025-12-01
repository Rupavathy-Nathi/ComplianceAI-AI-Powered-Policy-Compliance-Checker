package com.rupa.complianceai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PolicyUploadResponse {

    private Long id;
    private String name;
    private String message;
}
