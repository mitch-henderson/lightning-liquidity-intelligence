package com.lli.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "node_snapshots", indexes = {
    @Index(columnList = "node_id,timestamp")
})
public class NodeSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id", nullable = false)
    private Node node;

    @Column(nullable = false)
    private Instant timestamp = Instant.now();

    @Column(name = "total_capacity")
    private Long totalCapacity;

    @Column(name = "total_local_balance")
    private Long totalLocalBalance;

    @Column(name = "total_remote_balance")
    private Long totalRemoteBalance;

    @Column(name = "channel_count")
    private Integer channelCount;

    @Column(name = "fees_earned_7d")
    private Long feesEarned7d;

    @Column(name = "fees_earned_30d")
    private Long feesEarned30d;

    @Column(name = "forwards_7d")
    private Integer forwards7d;

    @Column(name = "forwards_30d")
    private Integer forwards30d;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Node getNode() { return node; }
    public void setNode(Node node) { this.node = node; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public Long getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(Long totalCapacity) { this.totalCapacity = totalCapacity; }
    public Long getTotalLocalBalance() { return totalLocalBalance; }
    public void setTotalLocalBalance(Long totalLocalBalance) { this.totalLocalBalance = totalLocalBalance; }
    public Long getTotalRemoteBalance() { return totalRemoteBalance; }
    public void setTotalRemoteBalance(Long totalRemoteBalance) { this.totalRemoteBalance = totalRemoteBalance; }
    public Integer getChannelCount() { return channelCount; }
    public void setChannelCount(Integer channelCount) { this.channelCount = channelCount; }
    public Long getFeesEarned7d() { return feesEarned7d; }
    public void setFeesEarned7d(Long feesEarned7d) { this.feesEarned7d = feesEarned7d; }
    public Long getFeesEarned30d() { return feesEarned30d; }
    public void setFeesEarned30d(Long feesEarned30d) { this.feesEarned30d = feesEarned30d; }
    public Integer getForwards7d() { return forwards7d; }
    public void setForwards7d(Integer forwards7d) { this.forwards7d = forwards7d; }
    public Integer getForwards30d() { return forwards30d; }
    public void setForwards30d(Integer forwards30d) { this.forwards30d = forwards30d; }
}
