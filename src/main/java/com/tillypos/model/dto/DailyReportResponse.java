package com.tillypos.model.dto;

import java.time.LocalDate;
import java.util.Map;

public record DailyReportResponse(
        LocalDate date,
        Integer totalSalesMinor,
        Integer totalTaxMinor,
        Integer discountsMinor,
        Map<String, Integer> paymentBreakdown,
        Integer transactionCount
) {
}
