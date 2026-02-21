package com.lli.service;

import com.lli.dto.*;
import com.lli.model.*;
import com.lli.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
public class NodeService {
    private final NodeRepository nodeRepo;
    private final AccountRepository accountRepo;
    private final PasswordEncoder passwordEncoder;

    public NodeService(NodeRepository nodeRepo, AccountRepository accountRepo, PasswordEncoder passwordEncoder) {
        this.nodeRepo = nodeRepo;
        this.accountRepo = accountRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public List<NodeResponse> getNodes(UUID accountId) {
        return nodeRepo.findByAccountId(accountId).stream()
                .map(n -> new NodeResponse(n.getId(), n.getPubkey(), n.getName(), n.getCreatedAt()))
                .toList();
    }

    @Transactional
    public NodeResponse createNode(UUID accountId, NodeRequest req) {
        Account account = accountRepo.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        Node node = new Node();
        node.setPubkey(req.pubkey());
        node.setName(req.name());
        node.setAccount(account);
        node = nodeRepo.save(node);
        return new NodeResponse(node.getId(), node.getPubkey(), node.getName(), node.getCreatedAt());
    }

    @Transactional
    public AgentTokenResponse generateAgentToken(UUID accountId, UUID nodeId) {
        Node node = nodeRepo.findByIdAndAccountId(nodeId, accountId)
                .orElseThrow(() -> new IllegalArgumentException("Node not found"));
        byte[] tokenBytes = new byte[32];
        new SecureRandom().nextBytes(tokenBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        node.setAgentTokenHash(passwordEncoder.encode(rawToken));
        nodeRepo.save(node);
        return new AgentTokenResponse(nodeId, rawToken);
    }

    public boolean validateAgentToken(UUID nodeId, String token) {
        return nodeRepo.findById(nodeId)
                .filter(n -> n.getAgentTokenHash() != null)
                .map(n -> passwordEncoder.matches(token, n.getAgentTokenHash()))
                .orElse(false);
    }

    public Node getNodeEntity(UUID nodeId) {
        return nodeRepo.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Node not found"));
    }

    public void verifyNodeAccess(UUID nodeId, UUID accountId) {
        nodeRepo.findByIdAndAccountId(nodeId, accountId)
                .orElseThrow(() -> new IllegalArgumentException("Node not found or access denied"));
    }
}
