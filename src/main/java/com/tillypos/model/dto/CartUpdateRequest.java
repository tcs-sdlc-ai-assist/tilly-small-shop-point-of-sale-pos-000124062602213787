package com.tillypos.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CartUpdateRequest(
        @NotNull @Valid List<CartItemRequest> items,
        Integer discountMinor
) {
}
