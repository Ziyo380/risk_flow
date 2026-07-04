package com.ziyo.riskflow.dto;

import java.util.List;

public record CsvImportResponse(
        String fileName,
        int totalRows,
        int importedRows,
        int failedRows,
        List<CsvImportError> errors
) {
}