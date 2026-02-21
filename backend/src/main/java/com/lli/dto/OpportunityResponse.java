package com.lli.dto;

import java.util.List;

public record OpportunityResponse(
    List<ChannelResponse> needsInbound,
    List<ChannelResponse> needsOutbound,
    List<ChannelResponse> highYield
) {}
