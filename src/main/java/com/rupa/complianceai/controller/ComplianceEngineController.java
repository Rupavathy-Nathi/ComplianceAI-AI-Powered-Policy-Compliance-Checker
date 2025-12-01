package com.rupa.complianceai.controller;

import com.rupa.complianceai.dto.ComplianceResponse;
import com.rupa.complianceai.service.ComplianceEngineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/compliance")
@RequiredArgsConstructor
public class ComplianceEngineController {

    private final ComplianceEngineService complianceEngineService;

    @PostMapping("/check")
    public ResponseEntity<ComplianceResponse> check(@RequestBody Map<String, String> body) {

        String scenario = body.get("scenario");

        ComplianceResponse response =
                complianceEngineService.checkCompliance(scenario);

        return ResponseEntity.ok(response);
    }
}
