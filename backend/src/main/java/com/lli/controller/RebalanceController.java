package com.lli.controller;

import com.lli.dto.RebalancePlanResponse;
import com.lli.security.UserPrincipal;
import com.lli.service.NodeService;
import com.lli.service.RebalanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/nodes/{nodeId}/rebalance-plans")
public class RebalanceController {
    private final RebalanceService rebalanceService;
    private final NodeService nodeService;

    public RebalanceController(RebalanceService rebalanceService, NodeService nodeService) {
        this.rebalanceService = rebalanceService;
        this.nodeService = nodeService;
    }

    @PostMapping
    public ResponseEntity<RebalancePlanResponse> createPlan(@PathVariable UUID nodeId,
                                                             @AuthenticationPrincipal UserPrincipal user) {
        nodeService.verifyNodeAccess(nodeId, user.getAccountId());
        return ResponseEntity.ok(rebalanceService.generatePlan(nodeId));
    }

    @GetMapping
    public ResponseEntity<List<RebalancePlanResponse>> getPlans(@PathVariable UUID nodeId,
                                                                 @AuthenticationPrincipal UserPrincipal user) {
        nodeService.verifyNodeAccess(nodeId, user.getAccountId());
        return ResponseEntity.ok(rebalanceService.getPlans(nodeId));
    }

    @PostMapping("/{planId}/approve")
    public ResponseEntity<RebalancePlanResponse> approvePlan(@PathVariable UUID nodeId,
                                                              @PathVariable UUID planId,
                                                              @AuthenticationPrincipal UserPrincipal user) {
        nodeService.verifyNodeAccess(nodeId, user.getAccountId());
        return ResponseEntity.ok(rebalanceService.approvePlan(nodeId, planId, user.getUserId(), user.getAccountId()));
    }

    @PostMapping("/{planId}/execute")
    public ResponseEntity<RebalancePlanResponse> executePlan(@PathVariable UUID nodeId,
                                                              @PathVariable UUID planId,
                                                              @AuthenticationPrincipal UserPrincipal user) {
        nodeService.verifyNodeAccess(nodeId, user.getAccountId());
        return ResponseEntity.ok(rebalanceService.markExecuted(nodeId, planId));
    }
}
