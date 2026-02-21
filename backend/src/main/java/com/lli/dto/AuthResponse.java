package com.lli.dto;

import java.util.UUID;

public record AuthResponse(
    String token,
    UUID userId,
    UUID accountId,
    String email,
    String role
) {}
