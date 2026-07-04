package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.MarketRateResponse;
import com.ziyo.riskflow.repository.MarketRateRepository;
import com.ziyo.riskflow.service.MarketRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
public class MarketController {
    private final MarketRateService marketRateService;

    @GetMapping("/rates/{pair}")
    public MarketRateResponse getRate(
            @PathVariable String pair,
            @RequestParam(defaultValue = "false") boolean refresh
    ){
        return marketRateService.getRate(pair, refresh);
    }
}
