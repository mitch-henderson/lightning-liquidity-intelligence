package com.lli.dto;

import java.time.Instant;
import java.util.UUID;

public record AlertResponse(
    UUID id,
    String type,
    String message,
    String severity,
    Boolean resolved,
    UUID channelId,
    Instant createdAt
) {}
