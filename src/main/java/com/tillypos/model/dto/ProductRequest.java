package com.tillypos.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @NotBlank @Size(max = 64) String name,
        @NotNull Long categoryId,
        @NotNull @Positive Integer priceMinor,
        Integer stockQty,
        Boolean active
) {
}
