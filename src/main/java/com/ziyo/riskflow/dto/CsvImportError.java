package com.ziyo.riskflow.dto;

public record CsvImportError(
        long rowNumber,
        String message
) {
}
