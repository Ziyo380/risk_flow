package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.RiskCheckRequest;
import com.ziyo.riskflow.dto.RiskCheckResponse;
import com.ziyo.riskflow.service.RiskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk")
@RequiredArgsConstructor
public class RiskController {

    private final RiskService riskService;

    @PostMapping("/check")
    public RiskCheckResponse checkRisk(
            @Valid @RequestBody RiskCheckRequest request
    ) {
        return riskService.checkRisk(request);
    }
}