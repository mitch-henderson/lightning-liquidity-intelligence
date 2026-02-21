package com.lli.controller;

import com.lli.dto.IngestPayload;
import com.lli.service.IngestService;
import com.lli.service.NodeService;
import com.lli.service.ScoringService;
import com.lli.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/ingest/v1")
public class IngestController {
    private final IngestService ingestService;
    private final NodeService nodeService;
    private final ScoringService scoringService;
    private final AlertService alertService;

    public IngestController(IngestService ingestService, NodeService nodeService,
                            ScoringService scoringService, AlertService alertService) {
        this.ingestService = ingestService;
        this.nodeService = nodeService;
        this.scoringService = scoringService;
        this.alertService = alertService;
    }

    @PostMapping("/node/{nodeId}")
    public ResponseEntity<?> ingest(@PathVariable UUID nodeId,
                                     @RequestHeader("X-Agent-Token") String agentToken,
                                     @RequestBody IngestPayload payload) {
        if (!nodeService.validateAgentToken(nodeId, agentToken)) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid agent token"));
        }
        ingestService.ingest(nodeId, payload);
        scoringService.computeScores(nodeId);
        alertService.evaluateAlertsForNode(nodeService.getNodeEntity(nodeId));
        return ResponseEntity.ok(Map.of("status", "ingested"));
    }
}
