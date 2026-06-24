package com.tillypos.model.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(
        Long id,
        Long cashierId,
        Integer subtotalMinor,
        Integer discountMinor,
        Integer taxMinor,
        Integer totalMinor,
        String status,
        LocalDateTime createdAt,
        List<SaleItemResponse> items,
        PaymentResponse payment
) {
}
