package com.ziyo.riskflow.service;

import com.ziyo.riskflow.dto.RiskRuleRequest;
import com.ziyo.riskflow.dto.RiskRuleResponse;
import com.ziyo.riskflow.entity.RiskRule;
import com.ziyo.riskflow.entity.User;
import com.ziyo.riskflow.repository.RiskRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RiskRuleService {

    private final RiskRuleRepository riskRuleRepository;
    private final UserAccessService userAccessService;

    @Transactional
    public RiskRuleResponse createOrUpdateRule(RiskRuleRequest request) {
        User user = userAccessService.requireCurrentUser(request.userId());

        RiskRule riskRule = riskRuleRepository.findByUser(user)
                .orElseGet(() -> RiskRule.builder()
                        .user(user)
                        .build());

        riskRule.setMaxRiskPercent(request.maxRiskPercent());
        riskRule.setMaxDailyLoss(request.maxDailyLoss());
        riskRule.setMaxOpenTrades(request.maxOpenTrades());

        RiskRule savedRule = riskRuleRepository.save(riskRule);

        return toResponse(savedRule);
    }

    @Transactional(readOnly = true)
    public RiskRuleResponse getRuleByUserId(Long userId) {
        User user = userAccessService.requireCurrentUser(userId);

        RiskRule riskRule = riskRuleRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Risk rule not found"));

        return toResponse(riskRule);
    }

    private RiskRuleResponse toResponse(RiskRule riskRule) {
        return new RiskRuleResponse(
                riskRule.getId(),
                riskRule.getUser().getId(),
                riskRule.getMaxRiskPercent(),
                riskRule.getMaxDailyLoss(),
                riskRule.getMaxOpenTrades()
        );
    }
}
