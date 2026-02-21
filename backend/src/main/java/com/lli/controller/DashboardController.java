package com.lli.controller;

import com.lli.dto.*;
import com.lli.security.UserPrincipal;
import com.lli.service.DashboardService;
import com.lli.service.NodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/nodes/{nodeId}")
public class DashboardController {
    private final DashboardService dashboardService;
    private final NodeService nodeService;

    public DashboardController(DashboardService dashboardService, NodeService nodeService) {
        this.dashboardService = dashboardService;
        this.nodeService = nodeService;
    }

    @GetMapping("/overview")
    public ResponseEntity<NodeOverviewResponse> getOverview(@PathVariable UUID nodeId,
                                                             @AuthenticationPrincipal UserPrincipal user) {
        nodeService.verifyNodeAccess(nodeId, user.getAccountId());
        return ResponseEntity.ok(dashboardService.getOverview(nodeId));
    }

    @GetMapping("/channels")
    public ResponseEntity<List<ChannelResponse>> getChannels(@PathVariable UUID nodeId,
                                                              @RequestParam(required = false) String sortBy,
                                                              @AuthenticationPrincipal UserPrincipal user) {
        nodeService.verifyNodeAccess(nodeId, user.getAccountId());
        return ResponseEntity.ok(dashboardService.getChannels(nodeId, sortBy));
    }

    @GetMapping("/opportunities")
    public ResponseEntity<OpportunityResponse> getOpportunities(@PathVariable UUID nodeId,
                                                                 @AuthenticationPrincipal UserPrincipal user) {
        nodeService.verifyNodeAccess(nodeId, user.getAccountId());
        return ResponseEntity.ok(dashboardService.getOpportunities(nodeId));
    }
}
