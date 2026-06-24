package com.tillypos.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank @Size(max = 32) String name,
        @NotBlank @Pattern(regexp = "^\\d{4,6}$") String pin,
        @NotBlank String role
) {
}
