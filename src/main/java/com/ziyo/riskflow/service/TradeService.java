package com.ziyo.riskflow.service;

import com.ziyo.riskflow.dto.*;
import com.ziyo.riskflow.entity.Trade;
import com.ziyo.riskflow.entity.TradingAccount;
import com.ziyo.riskflow.enums.TradeStatus;
import com.ziyo.riskflow.repository.TradeRepository;
import com.ziyo.riskflow.repository.TradingAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TradeService {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "openedAt",
            "closedAt",
            "profitLoss",
            "symbol",
            "status"
    );

    private final TradeRepository tradeRepository;
    private final TradingAccountRepository tradingAccountRepository;
    private final ProfitLossCalculator profitLossCalculator;
    private final RiskService riskService;
    private final UserAccessService userAccessService;

    @Transactional
    public TradeResponse createTrade(TradeCreateRequest request) {
        TradingAccount account = tradingAccountRepository.findById(request.accountId())
                .orElseThrow(() -> new IllegalArgumentException("Trading account not found"));

        userAccessService.requireAccountOwner(account);
        validateTradeRequest(request);

        if (request.status() == TradeStatus.OPEN) {
            enforceRiskLimit(request.accountId(), request.riskAmount());
        }

        BigDecimal profitLoss = profitLossCalculator.calculateForStatus(
                request.tradeType(),
                request.entryPrice(),
                request.exitPrice(),
                request.quantity(),
                request.status()
        );

        if (profitLoss != null) {
            applyProfitLoss(account, profitLoss);
        }

        Trade trade = Trade.builder()
                .account(account)
                .symbol(request.symbol().trim().toUpperCase())
                .tradeType(request.tradeType())
                .entryPrice(request.entryPrice())
                .exitPrice(request.exitPrice())
                .quantity(request.quantity())
                .profitLoss(profitLoss)
                .riskAmount(request.riskAmount())
                .status(request.status())
                .openedAt(request.openedAt())
                .closedAt(request.closedAt())
                .build();

        Trade savedTrade = tradeRepository.save(trade);

        return toResponse(savedTrade);
    }

    @Transactional(readOnly = true)
    public TradePageResponse getTradesByAccountId(
            Long accountId,
            TradeStatus status,
            int page,
            int size,
            String sortBy,
            String direction
    ){
        if (page<0){
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (size<1|| size >100 ){
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)){
            throw new IllegalArgumentException(
                    "Unsupported sort field. Allowed fields: " + ALLOWED_SORT_FIELDS
            );
        }

        TradingAccount account=tradingAccountRepository.findById(accountId)
                .orElseThrow(()-> new IllegalArgumentException("Trading account not found"));
        userAccessService.requireAccountOwner(account);

        Sort.Direction sortDirection=parseSortDirection(direction);

        Pageable pageable= PageRequest.of(
                page,
                size,
                Sort.by(sortDirection,sortBy)
        );

        Page<Trade> tradePage;

        if (status==null){
            tradePage=tradeRepository.findAllByAccount(account,pageable);
        } else {
            tradePage=tradeRepository.findAllByAccountAndStatus(
                    account,
                    status,
                    pageable
            );
        }

        List<TradeResponse> content =tradePage.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        return new TradePageResponse(
                content,
                tradePage.getNumber(),
                tradePage.getSize(),
                tradePage.getTotalPages(),
                tradePage.getTotalElements(),
                tradePage.getNumberOfElements(),
                tradePage.isFirst(),
                tradePage.isLast()
        );
    }
    private Sort.Direction parseSortDirection(String direction) {
        if ("asc".equalsIgnoreCase(direction)) {
            return Sort.Direction.ASC;
        }

        if ("desc".equalsIgnoreCase(direction)) {
            return Sort.Direction.DESC;
        }

        throw new IllegalArgumentException(
                "Direction must be either 'asc' or 'desc'"
        );
    }

    @Transactional(readOnly = true)
    public AccountStatisticsResponse getAccountStatistics(Long accountId){
        TradingAccount account = tradingAccountRepository.findById(accountId)
                .orElseThrow(()->new IllegalArgumentException("Trading account not found"));
        userAccessService.requireAccountOwner(account);

        List<Trade> trades=tradeRepository.findAllByAccount(account);
        List<Trade> closedTrades=trades.stream()
                .filter(trade -> trade.getStatus()==TradeStatus.CLOSED)
                .toList();

        long totalTrades=trades.size();

        long openTrades=trades.stream()
                .filter(trade -> trade.getStatus()==TradeStatus.OPEN)
                .count();

        long closedTradesCount=closedTrades.size();

        long winningTrades=closedTrades.stream()
                .filter(trade -> trade.getProfitLoss() !=null)
                .filter(trade -> trade.getProfitLoss().signum()>0)
                .count();

        long losingTrades=closedTrades.stream()
                .filter(trade -> trade.getProfitLoss()!= null)
                .filter(trade -> trade.getProfitLoss().signum()<0)
                .count();

        BigDecimal winRate=calculateWinRate(winningTrades,closedTradesCount);

        BigDecimal totalProfitloss=closedTrades.stream()
                .map(Trade::getProfitLoss)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal bestTrade=closedTrades.stream()
                .map(Trade::getProfitLoss)
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal worstTrade=closedTrades.stream()
                .map(Trade::getProfitLoss)
                .filter(Objects::nonNull)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        return new AccountStatisticsResponse(
                account.getId(),
                account.getName(),
                account.getCurrency(),
                totalTrades,
                openTrades,
                closedTradesCount,
                winningTrades,
                losingTrades,
                winRate,
                totalProfitloss,
                bestTrade,
                worstTrade
        );
    }

    private BigDecimal calculateWinRate(long winningTrades, long closedTradesCount){
        if (closedTradesCount==0){
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(winningTrades)
                .multiply(new BigDecimal("100"))
                .divide(
                        BigDecimal.valueOf(closedTradesCount),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    @Transactional
    public TradeResponse closeTrade(Long tradeId, CloseTradeRequest request){
        Trade trade=tradeRepository.findByIdForUpdate(tradeId)
                .orElseThrow(()-> new IllegalArgumentException("Trade not found"));
        userAccessService.requireAccountOwner(trade.getAccount());

        if (trade.getStatus() !=TradeStatus.OPEN){
            throw new IllegalArgumentException("Only open trades can be closed");
        }

        if (request.closedAt().isBefore(trade.getOpenedAt())){
            throw new IllegalArgumentException(
                    "Closed date cannot be before opened date"
            );
        }
        BigDecimal profitLoss=profitLossCalculator.calculate(
                trade.getTradeType(),
                trade.getEntryPrice(),
                request.exitPrice(),
                trade.getQuantity()
        );

        TradingAccount account=tradingAccountRepository.findByIdForUpdate(
                        trade.getAccount().getId()
                )
                .orElseThrow(() -> new IllegalArgumentException("Trading account not found"));
        applyProfitLoss(account, profitLoss);

        trade.setExitPrice(request.exitPrice());
        trade.setClosedAt(request.closedAt());
        trade.setProfitLoss(profitLoss);
        trade.setStatus(TradeStatus.CLOSED);

        return toResponse(trade);
    }

    private void validateTradeRequest(TradeCreateRequest request) {
        if (request.status() == TradeStatus.CLOSED) {
            if (request.exitPrice() == null) {
                throw new IllegalArgumentException("Exit price is required for closed trade");
            }

            if (request.closedAt() == null) {
                throw new IllegalArgumentException("Closed date is required for closed trade");
            }

            if (request.closedAt().isBefore(request.openedAt())) {
                throw new IllegalArgumentException("Closed date cannot be before opened date");
            }
        }

        if (request.status() == TradeStatus.OPEN) {
            if (request.exitPrice() != null) {
                throw new IllegalArgumentException("Open trade cannot have exit price");
            }

            if (request.closedAt() != null) {
                throw new IllegalArgumentException("Open trade cannot have closed date");
            }
        }
    }

    private void enforceRiskLimit(Long accountId, BigDecimal riskAmount) {
        RiskCheckResponse riskCheck = riskService.checkRisk(
                new RiskCheckRequest(accountId, riskAmount)
        );

        if (!riskCheck.allowed()) {
            throw new IllegalArgumentException(
                    "Trade risk check failed: "
                            + String.join("; ", riskCheck.reasons())
            );
        }
    }

    private void applyProfitLoss(TradingAccount account, BigDecimal profitLoss) {
        BigDecimal updatedBalance = account.getBalance().add(profitLoss);

        if (updatedBalance.signum() < 0) {
            throw new IllegalArgumentException(
                    "Trade cannot be closed because account balance would become negative"
            );
        }

        account.setBalance(updatedBalance);
    }

    private TradeResponse toResponse(Trade trade) {
        return new TradeResponse(
                trade.getId(),
                trade.getAccount().getId(),
                trade.getSymbol(),
                trade.getTradeType(),
                trade.getEntryPrice(),
                trade.getExitPrice(),
                trade.getQuantity(),
                trade.getProfitLoss(),
                trade.getRiskAmount(),
                trade.getStatus(),
                trade.getOpenedAt(),
                trade.getClosedAt()
        );
    }
}
