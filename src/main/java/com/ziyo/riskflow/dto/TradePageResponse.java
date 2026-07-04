package com.ziyo.riskflow.dto;

import java.util.List;

public record TradePageResponse(
        List<TradeResponse> content,

        int page,
        int size,
        int totalPages,
        long totalElements,
        int numberOfElements,

        boolean first,
        boolean last
) {
}