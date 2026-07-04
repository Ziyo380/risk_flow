package com.ziyo.riskflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record MonthlyReportRequest(

        @NotNull(message = "User id is required")
        Long userId,

        @NotBlank(message = "Report period is required")
        @Pattern(
                regexp = "^[0-9]{4}-(0[1-9]|1[0-2])$",
                message = "Period must have format yyyy-MM, for example 2026-06"
        )
        String period
) {
}