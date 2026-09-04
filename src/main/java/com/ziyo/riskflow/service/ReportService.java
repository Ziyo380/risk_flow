package com.ziyo.riskflow.service;

import com.ziyo.riskflow.dto.MonthlyReportRequest;
import com.ziyo.riskflow.dto.ReportResponse;
import com.ziyo.riskflow.entity.Report;
import com.ziyo.riskflow.entity.User;
import com.ziyo.riskflow.enums.ReportStatus;
import com.ziyo.riskflow.enums.ReportType;
import com.ziyo.riskflow.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final ReportAsyncService reportAsyncService;
    private final UserAccessService userAccessService;

    public ReportResponse createMonthlyReport(MonthlyReportRequest request){
        YearMonth period=YearMonth.parse(request.period());

        User user=userAccessService.requireCurrentUser(request.userId());

        Report report=Report.builder()
                .user(user)
                .type(ReportType.MONTHLY)
                .status(ReportStatus.PROCESSING)
                .reportPeriod(period.toString())
                .createdAt(LocalDateTime.now())
                .build();

        Report savedReport=reportRepository.save(report);

        reportAsyncService.generateMonthlyReport(savedReport.getId());

        return toResponse(savedReport);
    }

    @Transactional(readOnly = true)
    public ReportResponse getReportById(Long reportId){
        Report report=reportRepository.findById(reportId)
                .orElseThrow(()-> new IllegalArgumentException("Report not found"));
        userAccessService.requireReportOwner(report);
        return toResponse(report);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> getReportsByUserId(Long userId){
        User user=userAccessService.requireCurrentUser(userId);

        return reportRepository.findAllByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ReportResponse toResponse(Report report){
        return new ReportResponse(
                report.getId(),
                report.getUser().getId(),
                report.getType(),
                report.getStatus(),
                report.getReportPeriod(),
                report.getTotalTrades(),
                report.getWinningTrades(),
                report.getLosingTrades(),
                report.getTotalProfitLoss(),
                report.getWinRate(),
                report.getErrorMessage(),
                report.getCreatedAt(),
                report.getCompletedAt()
        );
    }
}
