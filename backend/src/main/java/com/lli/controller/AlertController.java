package com.lli.controller;

import com.lli.dto.AlertResponse;
import com.lli.security.UserPrincipal;
import com.lli.service.AlertService;
import com.lli.service.NodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/nodes/{nodeId}/alerts")
public class AlertController {
    private final AlertService alertService;
    private final NodeService nodeService;

    public AlertController(AlertService alertService, NodeService nodeService) {
        this.alertService = alertService;
        this.nodeService = nodeService;
    }

    @GetMapping
    public ResponseEntity<List<AlertResponse>> getAlerts(@PathVariable UUID nodeId,
                                                          @AuthenticationPrincipal UserPrincipal user) {
        nodeService.verifyNodeAccess(nodeId, user.getAccountId());
        return ResponseEntity.ok(alertService.getAlerts(nodeId));
    }
}
