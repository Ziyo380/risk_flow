package com.ziyo.riskflow.repository;

import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradingAccountRepository extends JpaRepository<TradingAccount,Long> {
    List<TradingAccount> findAllByUser(User user);

    boolean existsByIdAndUser(Long id, User user);
}
