package com.rupa.complianceai.service.impl;

import com.rupa.complianceai.dto.ComplianceResponse;
import com.rupa.complianceai.model.ComplianceRecord;
import com.rupa.complianceai.repository.ComplianceRecordRepository;
import com.rupa.complianceai.service.ComplianceEngineService;
import com.rupa.complianceai.service.LlmService;
import com.rupa.complianceai.utils.ComplianceParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ComplianceEngineServiceImpl implements ComplianceEngineService {

    private final LlmService llmService;
    private final ComplianceRecordRepository complianceRecordRepository;

    @Override
public ComplianceResponse checkCompliance(String scenario) {

    String raw = llmService.generateAnswer(
            "Analyze this query and reply ONLY in this format:\n" +
            "decision: <value>\n" +
            "risk_score: <value>\n" +
            "explanation: <value>\n\n" + scenario
    );

    String decision = ComplianceParser.extractValue(raw, "decision");
    int riskScore = ComplianceParser.extractRiskScore(raw);
    String explanation = ComplianceParser.extractValue(raw, "explanation");

    ComplianceResponse res = new ComplianceResponse();
    res.setDecision(decision);
    res.setRiskScore(riskScore);
    res.setExplanation(explanation);

    return res;
}

}
