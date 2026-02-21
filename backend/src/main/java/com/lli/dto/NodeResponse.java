package com.lli.dto;

import java.time.Instant;
import java.util.UUID;

public record NodeResponse(
    UUID id,
    String pubkey,
    String name,
    Instant createdAt
) {}
