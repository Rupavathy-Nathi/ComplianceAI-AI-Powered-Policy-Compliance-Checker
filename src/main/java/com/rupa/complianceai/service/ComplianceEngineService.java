package com.rupa.complianceai.service;

import com.rupa.complianceai.dto.ComplianceResponse;

public interface ComplianceEngineService {

    ComplianceResponse checkCompliance(String query);
}
