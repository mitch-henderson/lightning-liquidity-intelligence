package com.lli.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "channels", indexes = {
    @Index(columnList = "node_id"),
    @Index(columnList = "chan_id")
})
public class Channel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "node_id", nullable = false)
    private Node node;

    @Column(name = "chan_id", nullable = false)
    private String chanId;

    @Column(name = "remote_pubkey")
    private String remotePubkey;

    @Column(name = "remote_alias")
    private String remoteAlias;

    private Long capacity;
    private Boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Node getNode() { return node; }
    public void setNode(Node node) { this.node = node; }
    public String getChanId() { return chanId; }
    public void setChanId(String chanId) { this.chanId = chanId; }
    public String getRemotePubkey() { return remotePubkey; }
    public void setRemotePubkey(String remotePubkey) { this.remotePubkey = remotePubkey; }
    public String getRemoteAlias() { return remoteAlias; }
    public void setRemoteAlias(String remoteAlias) { this.remoteAlias = remoteAlias; }
    public Long getCapacity() { return capacity; }
    public void setCapacity(Long capacity) { this.capacity = capacity; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
