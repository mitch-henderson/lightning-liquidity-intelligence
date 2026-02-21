package com.lli.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "nodes", indexes = @Index(columnList = "account_id"))
public class Node {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String pubkey;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "agent_token_hash")
    private String agentTokenHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getPubkey() { return pubkey; }
    public void setPubkey(String pubkey) { this.pubkey = pubkey; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
    public String getAgentTokenHash() { return agentTokenHash; }
    public void setAgentTokenHash(String agentTokenHash) { this.agentTokenHash = agentTokenHash; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
