package com.tillypos.model.dto;

public record CategoryResponse(
        Long id,
        String name,
        Integer sortOrder,
        Boolean active
) {
}
