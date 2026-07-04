package com.ziyo.riskflow.service;

import com.ziyo.riskflow.dto.AccountCreateRequest;
import com.ziyo.riskflow.dto.AccountResponse;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.entity.User;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import com.ziyo.riskflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TradingAccountService {

    private final TradingAccountRepository tradingAccountRepository;
    private final UserRepository userRepository;

    @Transactional
    public AccountResponse createAccount(AccountCreateRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        TradingAccount account = TradingAccount.builder()
                .user(user)
                .name(request.name().trim())
                .balance(request.balance())
                .currency(request.currency().trim().toUpperCase())
                .createdAt(LocalDateTime.now())
                .build();

        TradingAccount savedAccount = tradingAccountRepository.save(account);

        return toResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return tradingAccountRepository.findAllByUser(user)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AccountResponse toResponse(TradingAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getUser().getId(),
                account.getName(),
                account.getBalance(),
                account.getCurrency(),
                account.getCreatedAt()
        );
    }
}