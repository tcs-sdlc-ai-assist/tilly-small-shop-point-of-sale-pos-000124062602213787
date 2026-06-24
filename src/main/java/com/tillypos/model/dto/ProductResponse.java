package com.tillypos.model.dto;

public record ProductResponse(
        Long id,
        String name,
        Long categoryId,
        String categoryName,
        Integer priceMinor,
        Integer stockQty,
        Boolean active
) {
}
