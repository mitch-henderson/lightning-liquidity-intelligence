package com.lli.service;

import com.lli.dto.*;
import com.lli.model.*;
import com.lli.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final NodeSnapshotRepository nodeSnapshotRepo;
    private final ChannelSnapshotRepository channelSnapshotRepo;
    private final ChannelRepository channelRepo;

    public DashboardService(NodeSnapshotRepository nodeSnapshotRepo,
                            ChannelSnapshotRepository channelSnapshotRepo,
                            ChannelRepository channelRepo) {
        this.nodeSnapshotRepo = nodeSnapshotRepo;
        this.channelSnapshotRepo = channelSnapshotRepo;
        this.channelRepo = channelRepo;
    }

    public NodeOverviewResponse getOverview(UUID nodeId) {
        return nodeSnapshotRepo.findFirstByNodeIdOrderByTimestampDesc(nodeId)
                .map(ns -> new NodeOverviewResponse(
                    ns.getTotalCapacity(),
                    ns.getTotalLocalBalance(),
                    ns.getTotalRemoteBalance(),
                    ns.getFeesEarned7d(),
                    ns.getFeesEarned30d(),
                    ns.getChannelCount(),
                    ns.getForwards7d(),
                    ns.getForwards30d()
                ))
                .orElse(new NodeOverviewResponse(0L, 0L, 0L, 0L, 0L, 0, 0, 0));
    }

    public List<ChannelResponse> getChannels(UUID nodeId, String sortBy) {
        List<ChannelSnapshot> snapshots = channelSnapshotRepo.findLatestByNodeId(nodeId);
        List<ChannelResponse> results = snapshots.stream()
                .map(this::toChannelResponse)
                .collect(Collectors.toList());

        if (sortBy != null) {
            switch (sortBy) {
                case "imbalance" -> results.sort(Comparator.comparing(ChannelResponse::imbalanceRatio, Comparator.nullsLast(Comparator.reverseOrder())));
                case "revenue" -> results.sort(Comparator.comparing(ChannelResponse::forwardRevenue30d, Comparator.nullsLast(Comparator.reverseOrder())));
                case "score" -> results.sort(Comparator.comparing(ChannelResponse::opportunityScore, Comparator.nullsLast(Comparator.reverseOrder())));
            }
        }
        return results;
    }

    public OpportunityResponse getOpportunities(UUID nodeId) {
        List<ChannelSnapshot> snapshots = channelSnapshotRepo.findLatestByNodeId(nodeId);
        List<ChannelResponse> all = snapshots.stream().map(this::toChannelResponse).toList();

        List<ChannelResponse> needsInbound = all.stream()
                .filter(c -> c.imbalanceRatio() != null && c.localBalance() != null && c.remoteBalance() != null
                        && c.localBalance() > c.remoteBalance() && c.imbalanceRatio() > 0.3)
                .sorted(Comparator.comparing(ChannelResponse::imbalanceRatio, Comparator.reverseOrder()))
                .limit(10)
                .toList();

        List<ChannelResponse> needsOutbound = all.stream()
                .filter(c -> c.imbalanceRatio() != null && c.localBalance() != null && c.remoteBalance() != null
                        && c.remoteBalance() > c.localBalance() && c.imbalanceRatio() > 0.3)
                .sorted(Comparator.comparing(ChannelResponse::imbalanceRatio, Comparator.reverseOrder()))
                .limit(10)
                .toList();

        List<ChannelResponse> highYield = all.stream()
                .filter(c -> c.forwardRevenue30d() != null && c.forwardRevenue30d() > 0)
                .sorted(Comparator.comparing(ChannelResponse::forwardRevenue30d, Comparator.reverseOrder()))
                .limit(10)
                .toList();

        return new OpportunityResponse(needsInbound, needsOutbound, highYield);
    }

    private ChannelResponse toChannelResponse(ChannelSnapshot cs) {
        Channel ch = cs.getChannel();
        return new ChannelResponse(
            ch.getId(), ch.getChanId(), ch.getRemotePubkey(), ch.getRemoteAlias(),
            cs.getCapacity(), cs.getLocalBalance(), cs.getRemoteBalance(),
            ch.getActive(), cs.getImbalanceRatio(), cs.getOpportunityScore(),
            cs.getForwardRevenue7d(), cs.getForwardRevenue30d(),
            cs.getForwards7d(), cs.getFeeRatePpm(), cs.getBaseFeeMsat(),
            cs.getFailureRate()
        );
    }
}
