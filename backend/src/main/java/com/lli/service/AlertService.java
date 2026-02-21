package com.lli.service;

import com.lli.dto.AlertResponse;
import com.lli.model.*;
import com.lli.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AlertService {
    private final AlertRepository alertRepo;
    private final NodeRepository nodeRepo;
    private final ChannelSnapshotRepository channelSnapshotRepo;

    public AlertService(AlertRepository alertRepo, NodeRepository nodeRepo,
                        ChannelSnapshotRepository channelSnapshotRepo) {
        this.alertRepo = alertRepo;
        this.nodeRepo = nodeRepo;
        this.channelSnapshotRepo = channelSnapshotRepo;
    }

    public List<AlertResponse> getAlerts(UUID nodeId) {
        return alertRepo.findByNodeIdOrderByCreatedAtDesc(nodeId).stream()
                .map(a -> new AlertResponse(a.getId(), a.getType().name(), a.getMessage(),
                        a.getSeverity(), a.getResolved(), a.getChannelId(), a.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void evaluateAlerts() {
        List<Node> nodes = nodeRepo.findAll();
        for (Node node : nodes) {
            evaluateAlertsForNode(node);
        }
    }

    @Transactional
    public void evaluateAlertsForNode(Node node) {
        List<ChannelSnapshot> snapshots = channelSnapshotRepo.findLatestByNodeId(node.getId());
        for (ChannelSnapshot cs : snapshots) {
            if (cs.getImbalanceRatio() != null && cs.getImbalanceRatio() > 0.8) {
                createAlert(node, cs.getChannel().getId(), Alert.AlertType.HIGH_IMBALANCE,
                    "Channel " + cs.getChannel().getChanId() + " imbalance > 80% (" +
                    String.format("%.1f%%", cs.getImbalanceRatio() * 100) + ")", "WARNING");
            }
            if (cs.getFailureRate() != null && cs.getFailureRate() > 0.1) {
                createAlert(node, cs.getChannel().getId(), Alert.AlertType.HIGH_FAILURE_RATE,
                    "Channel " + cs.getChannel().getChanId() + " failure rate > 10% (" +
                    String.format("%.1f%%", cs.getFailureRate() * 100) + ")", "WARNING");
            }
        }
    }

    private void createAlert(Node node, UUID channelId, Alert.AlertType type, String message, String severity) {
        Alert alert = new Alert();
        alert.setNode(node);
        alert.setChannelId(channelId);
        alert.setType(type);
        alert.setMessage(message);
        alert.setSeverity(severity);
        alertRepo.save(alert);
    }
}
