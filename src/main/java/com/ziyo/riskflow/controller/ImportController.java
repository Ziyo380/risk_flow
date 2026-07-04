package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.CsvImportResponse;
import com.ziyo.riskflow.service.CsvTradeImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {
    private final CsvTradeImportService csvTradeImportService;

    @PostMapping(
            value = "/trades/csv",
            consumes = "multipart/form-data"
    )
    @ResponseStatus(HttpStatus.CREATED)
    public CsvImportResponse importTradesFromCsv(
            @RequestParam Long accountId,
            @RequestParam MultipartFile file
            ){
        return csvTradeImportService.importTrades(accountId,file);
    }
}
