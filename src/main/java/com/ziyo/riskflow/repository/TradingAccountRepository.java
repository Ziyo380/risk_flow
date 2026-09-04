package com.ziyo.riskflow.repository;

import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TradingAccountRepository extends JpaRepository<TradingAccount,Long> {
    List<TradingAccount> findAllByUser(User user);

    boolean existsByIdAndUser(Long id, User user);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select account
            from TradingAccount account
            join fetch account.user
            where account.id = :id
            """)
    Optional<TradingAccount> findByIdForUpdate(@Param("id") Long id);
}
