package com.lli.service;

import com.lli.model.*;
import com.lli.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScoringService {
    private static final double IMBALANCE_WEIGHT = 0.35;
    private static final double DEMAND_WEIGHT = 0.25;
    private static final double YIELD_WEIGHT = 0.25;
    private static final double COST_WEIGHT = 0.15;

    private final NodeRepository nodeRepo;
    private final ChannelSnapshotRepository channelSnapshotRepo;

    public ScoringService(NodeRepository nodeRepo, ChannelSnapshotRepository channelSnapshotRepo) {
        this.nodeRepo = nodeRepo;
        this.channelSnapshotRepo = channelSnapshotRepo;
    }

    @Transactional
    public void computeScoresForAllNodes() {
        List<Node> nodes = nodeRepo.findAll();
        for (Node node : nodes) {
            computeScores(node.getId());
        }
    }

    @Transactional
    public void computeScores(java.util.UUID nodeId) {
        List<ChannelSnapshot> snapshots = channelSnapshotRepo.findLatestByNodeId(nodeId);
        if (snapshots.isEmpty()) return;

        double maxForwards = snapshots.stream()
                .mapToInt(s -> s.getForwards7d() != null ? s.getForwards7d() : 0).max().orElse(1);
        double maxRevenue = snapshots.stream()
                .mapToLong(s -> s.getForwardRevenue30d() != null ? s.getForwardRevenue30d() : 0).max().orElse(1);

        for (ChannelSnapshot cs : snapshots) {
            double imbalance = cs.getImbalanceRatio() != null ? cs.getImbalanceRatio() : 0;
            double demand = maxForwards > 0 ? (cs.getForwards7d() != null ? cs.getForwards7d() / maxForwards : 0) : 0;
            double yield = maxRevenue > 0 ? (cs.getForwardRevenue30d() != null ? cs.getForwardRevenue30d() / maxRevenue : 0) : 0;
            double estimatedCost = cs.getFeeRatePpm() != null ? cs.getFeeRatePpm() / 1_000_000.0 : 0.001;

            double score = (IMBALANCE_WEIGHT * imbalance) +
                           (DEMAND_WEIGHT * demand) +
                           (YIELD_WEIGHT * yield) -
                           (COST_WEIGHT * estimatedCost);

            cs.setOpportunityScore(Math.max(0, Math.round(score * 10000.0) / 10000.0));
            channelSnapshotRepo.save(cs);
        }
    }
}
