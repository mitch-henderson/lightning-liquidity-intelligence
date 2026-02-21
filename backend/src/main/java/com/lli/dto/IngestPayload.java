package com.lli.dto;

import java.util.List;

public record IngestPayload(
    NodeSummary nodeSummary,
    List<ChannelData> channels,
    ForwardingStats forwardingStats7d,
    ForwardingStats forwardingStats30d
) {
    public record NodeSummary(
        String pubkey,
        String alias,
        Long totalCapacity,
        Long totalLocalBalance,
        Long totalRemoteBalance,
        Integer channelCount
    ) {}

    public record ChannelData(
        String chanId,
        String remotePubkey,
        String remoteAlias,
        Long capacity,
        Long localBalance,
        Long remoteBalance,
        Boolean active,
        Long feeRatePpm,
        Long baseFeeMsat,
        Integer forwards7d,
        Integer forwards30d,
        Long forwardRevenue7d,
        Long forwardRevenue30d,
        Double failureRate
    ) {}

    public record ForwardingStats(
        Integer totalForwards,
        Long totalFeesEarned
    ) {}
}
