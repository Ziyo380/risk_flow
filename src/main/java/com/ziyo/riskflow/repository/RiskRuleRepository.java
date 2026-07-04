package com.ziyo.riskflow.repository;

import com.ziyo.riskflow.entity.RiskRule;
import com.ziyo.riskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RiskRuleRepository extends JpaRepository<RiskRule, Long> {
    Optional<RiskRule> findByUser(User user);
}
