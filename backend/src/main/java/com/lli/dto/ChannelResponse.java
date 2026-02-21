package com.lli.dto;

import java.util.UUID;

public record ChannelResponse(
    UUID id,
    String chanId,
    String remotePubkey,
    String remoteAlias,
    Long capacity,
    Long localBalance,
    Long remoteBalance,
    Boolean active,
    Double imbalanceRatio,
    Double opportunityScore,
    Long forwardRevenue7d,
    Long forwardRevenue30d,
    Integer forwards7d,
    Long feeRatePpm,
    Long baseFeeMsat,
    Double failureRate
) {}
