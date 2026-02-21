package com.lli.dto;

import java.util.UUID;

public record AgentTokenResponse(
    UUID nodeId,
    String agentToken
) {}
