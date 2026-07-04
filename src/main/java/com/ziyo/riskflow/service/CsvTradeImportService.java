package com.ziyo.riskflow.service;

import com.ziyo.riskflow.dto.CsvImportError;
import com.ziyo.riskflow.dto.CsvImportResponse;
import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.enums.TradeType;
import com.ziyo.riskflow.repository.TradeRepository;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CsvTradeImportService {

    private final TradingAccountRepository tradingAccountRepository;
    private final TradeRepository tradeRepository;

    @Transactional
    public CsvImportResponse importTrades(
            Long accountId,
            MultipartFile file
    ) {
        validateFile(file);

        TradingAccount account = tradingAccountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Trading account not found"));

        List<CsvImportError> errors = new ArrayList<>();
        List<Trade> validTrades = new ArrayList<>();

        long totalRows = 0;

        try (
                Reader reader = new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8
                );

                CSVParser csvParser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setIgnoreHeaderCase(true)
                        .setTrim(true)
                        .build()
                        .parse(reader)
        ) {
            validateHeaders(csvParser);

            for (CSVRecord record : csvParser) {
                totalRows++;

                try {
                    Trade trade = parseTrade(record, account);
                    validTrades.add(trade);

                } catch (IllegalArgumentException exception) {
                    errors.add(new CsvImportError(
                            record.getRecordNumber(),
                            exception.getMessage()
                    ));
                }
            }

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Cannot read CSV file: " + exception.getMessage()
            );
        }

        if (!validTrades.isEmpty()) {
            tradeRepository.saveAll(validTrades);
        }

        return new CsvImportResponse(
                file.getOriginalFilename(),
                Math.toIntExact(totalRows),
                validTrades.size(),
                errors.size(),
                errors
        );
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("CSV file is required");
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || !fileName.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IllegalArgumentException("Only CSV files are supported");
        }
    }

    private void validateHeaders(CSVParser csvParser) {
        List<String> requiredHeaders = List.of(
                "symbol",
                "tradeType",
                "entryPrice",
                "exitPrice",
                "quantity",
                "riskAmount",
                "status",
                "openedAt",
                "closedAt"
        );

        for (String header : requiredHeaders) {
            if (!csvParser.getHeaderMap().containsKey(header)) {
                throw new IllegalArgumentException(
                        "Missing required CSV header: " + header
                );
            }
        }
    }

    private Trade parseTrade(
            CSVRecord record,
            TradingAccount account
    ) {
        String symbol = requiredValue(record, "symbol").toUpperCase(Locale.ROOT);

        TradeType tradeType = parseTradeType(
                requiredValue(record, "tradeType")
        );

        BigDecimal entryPrice = parsePositiveDecimal(
                requiredValue(record, "entryPrice"),
                "entryPrice"
        );

        BigDecimal quantity = parsePositiveDecimal(
                requiredValue(record, "quantity"),
                "quantity"
        );

        BigDecimal riskAmount = parseNonNegativeDecimal(
                requiredValue(record, "riskAmount"),
                "riskAmount"
        );

        TradeStatus status = parseTradeStatus(
                requiredValue(record, "status")
        );

        LocalDateTime openedAt = parseDateTime(
                requiredValue(record, "openedAt"),
                "openedAt"
        );

        String exitPriceValue = optionalValue(record, "exitPrice");
        String closedAtValue = optionalValue(record, "closedAt");

        BigDecimal exitPrice = null;
        LocalDateTime closedAt = null;
        BigDecimal profitLoss = null;

        if (status == TradeStatus.CLOSED) {
            exitPrice = parsePositiveDecimal(exitPriceValue, "exitPrice");
            closedAt = parseDateTime(closedAtValue, "closedAt");

            if (closedAt.isBefore(openedAt)) {
                throw new IllegalArgumentException(
                        "closedAt cannot be before openedAt"
                );
            }

            profitLoss = calculateProfitLoss(
                    tradeType,
                    entryPrice,
                    exitPrice,
                    quantity
            );
        }

        if (status == TradeStatus.OPEN
                && (!exitPriceValue.isBlank() || !closedAtValue.isBlank())) {

            throw new IllegalArgumentException(
                    "Open trade must not have exitPrice or closedAt"
            );
        }

        return Trade.builder()
                .account(account)
                .symbol(symbol)
                .tradeType(tradeType)
                .entryPrice(entryPrice)
                .exitPrice(exitPrice)
                .quantity(quantity)
                .profitLoss(profitLoss)
                .riskAmount(riskAmount)
                .status(status)
                .openedAt(openedAt)
                .closedAt(closedAt)
                .build();
    }

    private String requiredValue(CSVRecord record, String column) {
        String value = optionalValue(record, column);

        if (value.isBlank()) {
            throw new IllegalArgumentException(
                    column + " is required"
            );
        }

        return value;
    }

    private String optionalValue(CSVRecord record, String column) {
        return record.isMapped(column)
                ? record.get(column).trim()
                : "";
    }

    private TradeType parseTradeType(String value) {
        try {
            return TradeType.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Unknown tradeType: " + value
            );
        }
    }

    private TradeStatus parseTradeStatus(String value) {
        try {
            return TradeStatus.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Unknown status: " + value
            );
        }
    }

    private BigDecimal parsePositiveDecimal(
            String value,
            String fieldName
    ) {
        try {
            BigDecimal result = new BigDecimal(value);

            if (result.signum() <= 0) {
                throw new IllegalArgumentException(
                        fieldName + " must be positive"
                );
            }

            return result;

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    fieldName + " must be a valid number"
            );
        }
    }

    private BigDecimal parseNonNegativeDecimal(
            String value,
            String fieldName
    ) {
        try {
            BigDecimal result = new BigDecimal(value);

            if (result.signum() < 0) {
                throw new IllegalArgumentException(
                        fieldName + " must be zero or positive"
                );
            }

            return result;

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    fieldName + " must be a valid number"
            );
        }
    }

    private LocalDateTime parseDateTime(
            String value,
            String fieldName
    ) {
        try {
            return LocalDateTime.parse(value);
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    fieldName + " must have format yyyy-MM-ddTHH:mm:ss"
            );
        }
    }

    private BigDecimal calculateProfitLoss(
            TradeType tradeType,
            BigDecimal entryPrice,
            BigDecimal exitPrice,
            BigDecimal quantity
    ) {
        BigDecimal difference;

        if (tradeType == TradeType.BUY) {
            difference = exitPrice.subtract(entryPrice);
        } else {
            difference = entryPrice.subtract(exitPrice);
        }

        return difference
                .multiply(quantity)
                .setScale(4, RoundingMode.HALF_UP);
    }
}