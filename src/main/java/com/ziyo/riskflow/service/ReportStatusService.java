package com.ziyo.riskflow.service;

import com.ziyo.riskflow.entity.Report;
import com.ziyo.riskflow.enums.ReportStatus;
import com.ziyo.riskflow.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReportStatusService {

    private final ReportRepository reportRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(Long reportId,Exception exception){
        Report report=reportRepository.findById(reportId)
                .orElseThrow(()-> new IllegalArgumentException("Report not found"));

        String errorMessage=exception.getMessage();

        if (errorMessage== null || errorMessage.isBlank()){
            errorMessage=exception.getClass().getSimpleName();
        }
        if (errorMessage.length() > 1000){
            errorMessage=errorMessage.substring(0,1000);
        }

        report.setStatus(ReportStatus.FAILED);
        report.setErrorMessage(errorMessage);
        report.setCompletedAt(LocalDateTime.now());

        reportRepository.save(report);
    }
}
