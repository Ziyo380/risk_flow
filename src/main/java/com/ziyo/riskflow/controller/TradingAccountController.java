package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.AccountCreateRequest;
import com.ziyo.riskflow.dto.AccountResponse;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import com.ziyo.riskflow.service.TradingAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class TradingAccountController {
    private final TradingAccountService tradingAccountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@Valid @RequestBody AccountCreateRequest request){
        return tradingAccountService.createAccount(request);
    }

    @GetMapping
    public List<AccountResponse> getAccounts(@RequestParam Long userId){
        return tradingAccountService.getAccountsByUserId(userId);
    }
}
