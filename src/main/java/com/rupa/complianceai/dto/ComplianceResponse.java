package com.rupa.complianceai.dto;
import lombok.Data;
import java.util.List;
public class ComplianceResponse {

    private String decision;
    private int riskScore;
    private String explanation;
    private List<String> policyChunksUsed;

    public ComplianceResponse() {
    }

    public ComplianceResponse(String decision, int riskScore, String explanation) {
        this.decision = decision;
        this.riskScore = riskScore;
        this.explanation = explanation;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
