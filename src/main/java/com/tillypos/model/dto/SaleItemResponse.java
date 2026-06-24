package com.tillypos.model.dto;

public record SaleItemResponse(
        Long id,
        Long productId,
        String nameSnapshot,
        Integer unitPriceMinor,
        Integer qty,
        Integer lineTotalMinor
) {
}
