package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.CloseTradeRequest;
import com.ziyo.riskflow.dto.TradeCreateRequest;
import com.ziyo.riskflow.dto.TradePageResponse;
import com.ziyo.riskflow.dto.TradeResponse;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.service.TradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController {
    private final TradeService tradeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TradeResponse createTrade(@Valid @RequestBody TradeCreateRequest request){
        return tradeService.createTrade(request);
    }

    @PatchMapping("/{tradeId}/close")
    public TradeResponse closeTrade(
            @PathVariable Long tradeId,
            @Valid @RequestBody CloseTradeRequest request){
        return tradeService.closeTrade(tradeId,request);
    }

    @GetMapping("/account/{accountId}")
    public TradePageResponse getTradeByAccount(
            @PathVariable Long accountId,

            @RequestParam(required = false) TradeStatus status,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "openedAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction
            ){
        return tradeService.getTradesByAccountId(
                accountId,
                status,
                page,
                size,
                sortBy,
                direction);
    }

}
