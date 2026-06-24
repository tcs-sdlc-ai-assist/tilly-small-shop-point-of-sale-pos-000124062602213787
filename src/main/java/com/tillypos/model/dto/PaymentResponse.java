package com.tillypos.model.dto;

public record PaymentResponse(
        Long id,
        String method,
        Integer amountMinor,
        Integer changeMinor
) {
}
