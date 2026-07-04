package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.RiskRuleRequest;
import com.ziyo.riskflow.dto.RiskRuleResponse;
import com.ziyo.riskflow.repository.RiskRuleRepository;
import com.ziyo.riskflow.service.RiskRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/risk/rules")
@RequiredArgsConstructor
public class RiskRuleController {
    private final RiskRuleService riskRuleService;

    @PutMapping
    public RiskRuleResponse createOrUpdateRules(
            @Valid @RequestBody RiskRuleRequest request
            ){
        return riskRuleService.createOrUpdateRule(request);
    }

    @GetMapping
    public RiskRuleResponse getRule(@RequestParam Long userId){
        return riskRuleService.getRuleByUserId(userId);
    }
}
