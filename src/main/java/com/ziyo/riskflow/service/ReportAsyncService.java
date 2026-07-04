package com.ziyo.riskflow.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportAsyncService {

    private final ReportGenerationService reportGenerationService;
    private final ReportStatusService reportStatusService;

    @Async("reportTaskExecutor")
    public void generateMonthlyReport(Long reportId){
        try {
            reportGenerationService.generateMonthlyReport(reportId);
        }catch (Exception exception){
            reportStatusService.markFailed(reportId,exception);
        }
    }
}
