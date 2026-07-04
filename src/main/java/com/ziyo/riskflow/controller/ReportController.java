package com.ziyo.riskflow.controller;

import com.ziyo.riskflow.dto.MonthlyReportRequest;
import com.ziyo.riskflow.dto.ReportResponse;
import com.ziyo.riskflow.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @PostMapping("/monthly")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ReportResponse createMonthlyReport(
            @Valid @RequestBody MonthlyReportRequest request
            ){
        return reportService.createMonthlyReport(request);
    }

    @GetMapping("/{reportId}")
    public ReportResponse getReport(@PathVariable Long reportId){
        return reportService.getReportById(reportId);
    }

    @GetMapping
    public List<ReportResponse> getUserReports(
            @RequestParam Long userId
    ){
        return reportService.getReportsByUserId(userId);
    }
}
