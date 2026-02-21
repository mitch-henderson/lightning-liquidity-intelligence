package com.lli.dto;

import jakarta.validation.constraints.NotBlank;

public record NodeRequest(
    @NotBlank String pubkey,
    @NotBlank String name
) {}
