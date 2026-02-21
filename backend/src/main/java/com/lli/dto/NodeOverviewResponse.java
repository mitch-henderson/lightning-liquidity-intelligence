package com.lli.dto;

public record NodeOverviewResponse(
    Long totalCapacity,
    Long totalLocalLiquidity,
    Long totalRemoteLiquidity,
    Long feesEarned7d,
    Long feesEarned30d,
    Integer channelCount,
    Integer forwards7d,
    Integer forwards30d
) {}
