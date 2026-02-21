package com.lli.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "rebalance_plan_items")
public class RebalancePlanItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private RebalancePlan plan;

    @Column(name = "from_channel_id", nullable = false)
    private UUID fromChannelId;

    @Column(name = "to_channel_id", nullable = false)
    private UUID toChannelId;

    @Column(name = "amount_sat")
    private Long amountSat;

    @Column(name = "estimated_cost_sat")
    private Long estimatedCostSat;

    @Column(name = "confidence_level")
    private Double confidenceLevel;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public RebalancePlan getPlan() { return plan; }
    public void setPlan(RebalancePlan plan) { this.plan = plan; }
    public UUID getFromChannelId() { return fromChannelId; }
    public void setFromChannelId(UUID fromChannelId) { this.fromChannelId = fromChannelId; }
    public UUID getToChannelId() { return toChannelId; }
    public void setToChannelId(UUID toChannelId) { this.toChannelId = toChannelId; }
    public Long getAmountSat() { return amountSat; }
    public void setAmountSat(Long amountSat) { this.amountSat = amountSat; }
    public Long getEstimatedCostSat() { return estimatedCostSat; }
    public void setEstimatedCostSat(Long estimatedCostSat) { this.estimatedCostSat = estimatedCostSat; }
    public Double getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(Double confidenceLevel) { this.confidenceLevel = confidenceLevel; }
}
