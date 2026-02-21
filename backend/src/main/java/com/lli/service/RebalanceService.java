package com.lli.service;

import com.lli.dto.RebalancePlanResponse;
import com.lli.dto.RebalancePlanResponse.RebalancePlanItemResponse;
import com.lli.model.*;
import com.lli.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class RebalanceService {
    private final RebalancePlanRepository planRepo;
    private final ChannelSnapshotRepository channelSnapshotRepo;
    private final ChannelRepository channelRepo;
    private final NodeRepository nodeRepo;
    private final AuditLogRepository auditLogRepo;

    public RebalanceService(RebalancePlanRepository planRepo, ChannelSnapshotRepository channelSnapshotRepo,
                            ChannelRepository channelRepo, NodeRepository nodeRepo,
                            AuditLogRepository auditLogRepo) {
        this.planRepo = planRepo;
        this.channelSnapshotRepo = channelSnapshotRepo;
        this.channelRepo = channelRepo;
        this.nodeRepo = nodeRepo;
        this.auditLogRepo = auditLogRepo;
    }

    @Transactional
    public RebalancePlanResponse generatePlan(UUID nodeId) {
        Node node = nodeRepo.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Node not found"));

        List<ChannelSnapshot> snapshots = channelSnapshotRepo.findLatestByNodeId(nodeId);
        List<ChannelSnapshot> overFunded = new ArrayList<>();
        List<ChannelSnapshot> underFunded = new ArrayList<>();

        for (ChannelSnapshot cs : snapshots) {
            if (cs.getLocalBalance() == null || cs.getRemoteBalance() == null || cs.getCapacity() == null) continue;
            double ratio = (double) cs.getLocalBalance() / cs.getCapacity();
            if (ratio > 0.65) overFunded.add(cs);
            else if (ratio < 0.35) underFunded.add(cs);
        }

        overFunded.sort(Comparator.comparingDouble(cs -> -((double) cs.getLocalBalance() / cs.getCapacity())));
        underFunded.sort(Comparator.comparingDouble(cs -> (double) cs.getLocalBalance() / cs.getCapacity()));

        RebalancePlan plan = new RebalancePlan();
        plan.setNode(node);
        plan.setStatus(RebalancePlan.Status.DRAFT);

        int pairCount = Math.min(overFunded.size(), underFunded.size());
        for (int i = 0; i < pairCount && i < 5; i++) {
            ChannelSnapshot from = overFunded.get(i);
            ChannelSnapshot to = underFunded.get(i);

            long excess = from.getLocalBalance() - (from.getCapacity() / 2);
            long deficit = (to.getCapacity() / 2) - to.getLocalBalance();
            long amount = Math.min(excess, deficit);

            RebalancePlanItem item = new RebalancePlanItem();
            item.setPlan(plan);
            item.setFromChannelId(from.getChannel().getId());
            item.setToChannelId(to.getChannel().getId());
            item.setAmountSat(amount);
            item.setEstimatedCostSat(Math.max(1, amount / 1000));
            item.setConfidenceLevel(Math.max(0.3, 1.0 - (from.getImbalanceRatio() != null ? from.getImbalanceRatio() * 0.5 : 0.25)));
            plan.getItems().add(item);
        }

        plan = planRepo.save(plan);
        return toPlanResponse(plan);
    }

    public List<RebalancePlanResponse> getPlans(UUID nodeId) {
        return planRepo.findByNodeIdOrderByCreatedAtDesc(nodeId).stream()
                .map(this::toPlanResponse)
                .toList();
    }

    @Transactional
    public RebalancePlanResponse approvePlan(UUID nodeId, UUID planId, UUID userId, UUID accountId) {
        RebalancePlan plan = planRepo.findByIdAndNodeId(planId, nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        plan.setStatus(RebalancePlan.Status.APPROVED);
        plan.setApprovedAt(Instant.now());
        plan.setApprovedBy(userId);
        plan = planRepo.save(plan);

        AuditLog audit = new AuditLog();
        audit.setAccountId(accountId);
        audit.setUserId(userId);
        audit.setAction("APPROVE_REBALANCE_PLAN");
        audit.setEntityType("RebalancePlan");
        audit.setEntityId(planId.toString());
        auditLogRepo.save(audit);

        return toPlanResponse(plan);
    }

    @Transactional
    public RebalancePlanResponse markExecuted(UUID nodeId, UUID planId) {
        RebalancePlan plan = planRepo.findByIdAndNodeId(planId, nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        plan.setStatus(RebalancePlan.Status.EXECUTED);
        plan = planRepo.save(plan);
        return toPlanResponse(plan);
    }

    private RebalancePlanResponse toPlanResponse(RebalancePlan plan) {
        List<RebalancePlanItemResponse> items = plan.getItems().stream()
                .map(item -> {
                    String fromAlias = channelRepo.findById(item.getFromChannelId())
                            .map(Channel::getRemoteAlias).orElse("Unknown");
                    String toAlias = channelRepo.findById(item.getToChannelId())
                            .map(Channel::getRemoteAlias).orElse("Unknown");
                    return new RebalancePlanItemResponse(item.getId(), item.getFromChannelId(), fromAlias,
                            item.getToChannelId(), toAlias, item.getAmountSat(),
                            item.getEstimatedCostSat(), item.getConfidenceLevel());
                }).toList();
        return new RebalancePlanResponse(plan.getId(), plan.getStatus().name(),
                plan.getCreatedAt(), plan.getApprovedAt(), items);
    }
}
