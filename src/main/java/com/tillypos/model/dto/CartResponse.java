package com.tillypos.model.dto;

import java.util.List;

public record CartResponse(
        List<CartItemResponse> items,
        Integer subtotalMinor,
        Integer discountMinor,
        Integer taxMinor,
        Integer totalMinor
) {
}
