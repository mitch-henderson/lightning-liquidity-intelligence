package com.lli.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RebalancePlanResponse(
    UUID id,
    String status,
    Instant createdAt,
    Instant approvedAt,
    List<RebalancePlanItemResponse> items
) {
    public record RebalancePlanItemResponse(
        UUID id,
        UUID fromChannelId,
        String fromChannelAlias,
        UUID toChannelId,
        String toChannelAlias,
        Long amountSat,
        Long estimatedCostSat,
        Double confidenceLevel
    ) {}
}
