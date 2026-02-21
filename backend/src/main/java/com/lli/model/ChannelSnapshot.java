package com.lli.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "channel_snapshots", indexes = {
    @Index(columnList = "channel_id,timestamp"),
    @Index(columnList = "node_id,timestamp")
})
public class ChannelSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "channel_id", nullable = false)
    private Channel channel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id", nullable = false)
    private Node node;

    @Column(nullable = false)
    private Instant timestamp = Instant.now();

    @Column(name = "local_balance")
    private Long localBalance;

    @Column(name = "remote_balance")
    private Long remoteBalance;

    private Long capacity;

    @Column(name = "forwards_7d")
    private Integer forwards7d;

    @Column(name = "forwards_30d")
    private Integer forwards30d;

    @Column(name = "forward_revenue_7d")
    private Long forwardRevenue7d;

    @Column(name = "forward_revenue_30d")
    private Long forwardRevenue30d;

    @Column(name = "fee_rate_ppm")
    private Long feeRatePpm;

    @Column(name = "base_fee_msat")
    private Long baseFeeMsat;

    @Column(name = "imbalance_ratio")
    private Double imbalanceRatio;

    @Column(name = "opportunity_score")
    private Double opportunityScore;

    @Column(name = "failure_rate")
    private Double failureRate;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Channel getChannel() { return channel; }
    public void setChannel(Channel channel) { this.channel = channel; }
    public Node getNode() { return node; }
    public void setNode(Node node) { this.node = node; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public Long getLocalBalance() { return localBalance; }
    public void setLocalBalance(Long localBalance) { this.localBalance = localBalance; }
    public Long getRemoteBalance() { return remoteBalance; }
    public void setRemoteBalance(Long remoteBalance) { this.remoteBalance = remoteBalance; }
    public Long getCapacity() { return capacity; }
    public void setCapacity(Long capacity) { this.capacity = capacity; }
    public Integer getForwards7d() { return forwards7d; }
    public void setForwards7d(Integer forwards7d) { this.forwards7d = forwards7d; }
    public Integer getForwards30d() { return forwards30d; }
    public void setForwards30d(Integer forwards30d) { this.forwards30d = forwards30d; }
    public Long getForwardRevenue7d() { return forwardRevenue7d; }
    public void setForwardRevenue7d(Long forwardRevenue7d) { this.forwardRevenue7d = forwardRevenue7d; }
    public Long getForwardRevenue30d() { return forwardRevenue30d; }
    public void setForwardRevenue30d(Long forwardRevenue30d) { this.forwardRevenue30d = forwardRevenue30d; }
    public Long getFeeRatePpm() { return feeRatePpm; }
    public void setFeeRatePpm(Long feeRatePpm) { this.feeRatePpm = feeRatePpm; }
    public Long getBaseFeeMsat() { return baseFeeMsat; }
    public void setBaseFeeMsat(Long baseFeeMsat) { this.baseFeeMsat = baseFeeMsat; }
    public Double getImbalanceRatio() { return imbalanceRatio; }
    public void setImbalanceRatio(Double imbalanceRatio) { this.imbalanceRatio = imbalanceRatio; }
    public Double getOpportunityScore() { return opportunityScore; }
    public void setOpportunityScore(Double opportunityScore) { this.opportunityScore = opportunityScore; }
    public Double getFailureRate() { return failureRate; }
    public void setFailureRate(Double failureRate) { this.failureRate = failureRate; }
}
