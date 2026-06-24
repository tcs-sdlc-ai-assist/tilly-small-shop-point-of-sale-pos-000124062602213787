package com.tillypos.model.dto;

public record CartItemResponse(
        Long productId,
        String productName,
        Integer unitPriceMinor,
        Integer qty,
        Integer discountMinor,
        Integer lineTotalMinor
) {
}
