package com.lli.controller;

import com.lli.dto.*;
import com.lli.security.UserPrincipal;
import com.lli.service.NodeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/nodes")
public class NodeController {
    private final NodeService nodeService;

    public NodeController(NodeService nodeService) {
        this.nodeService = nodeService;
    }

    @GetMapping
    public ResponseEntity<List<NodeResponse>> getNodes(@AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(nodeService.getNodes(user.getAccountId()));
    }

    @PostMapping
    public ResponseEntity<NodeResponse> createNode(@AuthenticationPrincipal UserPrincipal user,
                                                    @Valid @RequestBody NodeRequest req) {
        return ResponseEntity.ok(nodeService.createNode(user.getAccountId(), req));
    }

    @PostMapping("/{nodeId}/generate-token")
    public ResponseEntity<AgentTokenResponse> generateToken(@AuthenticationPrincipal UserPrincipal user,
                                                             @PathVariable UUID nodeId) {
        return ResponseEntity.ok(nodeService.generateAgentToken(user.getAccountId(), nodeId));
    }
}
